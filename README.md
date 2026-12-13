# App Promotoria

Sistema de **contagem de estoque** para promotores de vendas, com **sugestão de pedido**.
Trabalho da disciplina de Programação Orientada a Objetos (ADS).

O promotor vai até a loja (o cliente), conta quanto há de cada produto e envia a contagem.
Com as duas últimas contagens de um cliente, o sistema calcula quanto a loja vendeu e
sugere quanto pedir de cada produto.

> Versão simplificada, reescrita em Java + Spring Boot, de um app feito originalmente em
> Python (FastAPI + Vue).

## Funcionalidades

| Tela | O que faz |
|---|---|
| **Clientes** | Lista as lojas, cada uma com o botão **Contar estoque**. Mostra "✓ Contado hoje" ou a data da última contagem. |
| **Contagem** | Um cartão por produto, com dois campos: **caixas** e **unidades** soltas. O total em unidades aparece na hora. Produto deixado em branco não é enviado. |
| **Envios** | Lista as contagens enviadas (da mais nova para a mais velha). Dá para ver os itens, **editar** os números e excluir o envio. |
| **Sugestão de pedido** | Escolhe o cliente e vê, produto a produto, o estoque anterior, o atual, quanto vendeu e quanto pedir. O **fator de giro** de cada produto pode ser ajustado ali mesmo. |
| **Cadastros** | Cadastra, altera e exclui clientes (nome e CNPJ opcional) e produtos (nome e unidades por caixa). |

### O fluxo

```
contou o estoque → enviou → já aparece em Envios e na Sugestão de pedido
                                   │
                                   └─ editou o envio → a sugestão já recalcula
```

### A conta

```
total do produto = caixas × unidades por caixa + unidades
vendeu           = estoque anterior − estoque atual          (negativo vale 0)
sugestão         = vendeu × fator de giro − estoque atual     (negativo vale 0, arredonda para cima)
```

- **Estoque anterior** é a penúltima contagem do cliente; **estoque atual**, a última.
- Se o estoque subiu (chegou mercadoria), a venda vale 0 — estoque que subiu não é venda.
- Produto que não aparece numa das contagens conta como 0 nela.
- O **fator de giro** vai de 1 a 3 (padrão 2): com 1 o pedido só repõe o que vendeu; com 2,
  dobra a cobertura. Cada produto tem o seu fator em cada cliente.
- Com uma contagem só ainda não há venda: a sugestão começa na segunda contagem.

**Exemplo:** estoque anterior 30, estoque atual 18, fator 2 →
vendeu 30 − 18 = **12** → sugestão 12 × 2 − 18 = **6 unidades**.

## Tecnologias

- **Java 25**
- **Spring Boot 4.1** (Spring Web MVC + Spring Data JPA / Hibernate)
- **PostgreSQL**
- **HTML, CSS e JavaScript** puros (sem framework), servidos pelo próprio Spring Boot
- **Maven** (com Maven Wrapper) e **JUnit** para os testes

## Conceitos de POO usados

| Conceito | Onde está no código |
|---|---|
| **Classes e objetos** | `Cliente`, `Produto`, `Contagem`, `ItemContagem`, `FatorGiro`, `SugestaoPedido`… Ex.: `new Contagem(cliente)` cria uma contagem para aquele cliente. |
| **Encapsulamento** | Todos os atributos são `private`. `ItemContagem.setCaixas()` recusa número negativo; `FatorGiro.setFator()` só aceita de 1 a 3. Os itens de uma contagem só mudam por `Contagem.informarQuantidade()`: `getItens()` devolve uma lista que não pode ser alterada de fora. |
| **Herança** | `EntidadeBase` (id e data de criação) é a mãe de todas as entidades. `Cadastro` herda dela e é a mãe de `Cliente` e `Produto`. As exceções também: `NaoEncontradoException` → `RegraDeNegocioException` → `RuntimeException`. |
| **Abstração** | `EntidadeBase` e `Cadastro` são classes **abstratas** (não existe "um cadastro" sozinho). `Cadastro.getTipo()` é um **método abstrato** que cada filha implementa. |
| **Polimorfismo** | `validar()` é sobrescrito em `Cliente` (confere o CNPJ) e em `Produto` (confere as unidades por caixa), e os dois chamam `super.validar()` (confere o nome). Dentro de `Cadastro.validar()`, a chamada a `getTipo()` vira "cliente" ou "produto" conforme o objeto. `equals()`, `hashCode()` e `toString()` sobrescrevem os da classe `Object`. |
| **Interfaces** | Os repositórios estendem a interface `JpaRepository` e o Spring cria a implementação sozinho. `DadosIniciais` implementa `CommandLineRunner`. |
| **Associação e composição** | `Contagem` → `Cliente` e `ItemContagem` → `Produto` são associações. `Contagem` é **dona** dos seus `ItemContagem` (composição): o item nasce e morre com a contagem (`cascade` + `orphanRemoval`). |
| **Records** | `ContagemForm`, `ItemForm` e `FatorForm` são `record`s: objetos imutáveis que só carregam os dados que a tela envia. |

### Diagrama de classes

```mermaid
classDiagram
    class EntidadeBase {
        <<abstract>>
        -Long id
        -LocalDateTime criadoEm
        +equals(Object) boolean
        +hashCode() int
    }
    class Cadastro {
        <<abstract>>
        -String nome
        +getTipo()* String
        +validar() void
    }
    class Cliente {
        -String cnpj
        +validar() void
    }
    class Produto {
        -int unidadesPorCaixa
        +validar() void
    }
    class Contagem {
        -LocalDateTime dataContagem
        -LocalDateTime editadaEm
        +informarQuantidade(Produto, int, int) void
        +estoqueDoProduto(Produto) int
        +getTotalDeUnidades() int
    }
    class ItemContagem {
        -int caixas
        -int unidades
        +getTotalUnidades() int
    }
    class FatorGiro {
        -double fator
        +setFator(double) void
    }
    class SugestaoPedido {
        +getItens() List~ItemSugestao~
        +getTotalDeUnidades() int
    }
    class ItemSugestao {
        -Integer estoqueAnterior
        -int estoqueAtual
        -double fatorGiro
        +getVendido() int
        +getSugestao() int
    }

    EntidadeBase <|-- Cadastro
    Cadastro <|-- Cliente
    Cadastro <|-- Produto
    EntidadeBase <|-- Contagem
    EntidadeBase <|-- ItemContagem
    EntidadeBase <|-- FatorGiro
    Contagem --> Cliente
    Contagem *-- ItemContagem : itens
    ItemContagem --> Produto
    FatorGiro --> Cliente
    FatorGiro --> Produto
    SugestaoPedido *-- ItemSugestao
    ItemSugestao --> Produto
```

## Estrutura do projeto

Todas as classes Java ficam numa pasta só:

```
src/main/java/br/com/promotoria/
├── PromotoriaApplication.java     início do sistema (main)
├── EntidadeBase.java              classe mãe abstrata: id e data de criação
├── Cadastro.java                  classe mãe abstrata de Cliente e Produto
├── Cliente.java                   a loja                                   (tabela clientes)
├── Produto.java                   o produto contado                         (tabela produtos)
├── Contagem.java                  um envio de contagem                      (tabela contagens)
├── ItemContagem.java              caixas e unidades de um produto           (tabela itens_contagem)
├── FatorGiro.java                 fator de giro de um produto num cliente   (tabela fatores_giro)
├── SugestaoPedido.java            monta a sugestão com as duas últimas contagens
├── ItemSugestao.java              a conta de um produto: vendeu e sugestão
├── ClienteRepository.java         acesso ao banco (Spring Data JPA)
├── ProdutoRepository.java
├── ContagemRepository.java
├── FatorGiroRepository.java
├── ClienteController.java         endereços da API (/api/...)
├── ProdutoController.java
├── ContagemController.java
├── SugestaoController.java
├── RegraDeNegocioException.java   erro com mensagem para o usuário (400)
├── NaoEncontradoException.java    registro não encontrado (404)
├── TratadorDeErros.java           transforma as exceções em JSON para a tela
└── DadosIniciais.java             cadastra clientes e produtos de exemplo no banco vazio

src/main/resources/
├── application.properties         conexão com o PostgreSQL
└── static/                        o frontend
    ├── index.html                 Clientes
    ├── contagem.html              Contagem (nova ou edição de um envio)
    ├── envios.html                Envios
    ├── sugestao.html              Sugestão de pedido
    ├── cadastros.html             Cadastros
    ├── css/style.css
    └── js/                        um arquivo por tela + comum.js

src/test/java/br/com/promotoria/
└── SugestaoPedidoTest.java        testes das regras (sem banco)
```

## Como executar

### 1. Pré-requisitos

- **JDK 25**
- **PostgreSQL** instalado — ou **Docker**, para subir o banco num contêiner

Não precisa instalar o Maven: o projeto vem com o Maven Wrapper (`mvnw`).

### 2. Banco de dados

**Opção A — PostgreSQL instalado na máquina:** crie o banco `promotoria`.

```sql
CREATE DATABASE promotoria;
```

O sistema conecta em `localhost:5432` com usuário `postgres` e senha `postgres`. Se o seu
usuário ou senha forem outros, troque em `src/main/resources/application.properties` ou
defina as variáveis de ambiente `DB_USER` e `DB_PASSWORD`.

**Opção B — Docker:** na pasta do projeto,

```bash
docker compose up -d
```

As **tabelas são criadas sozinhas** quando o sistema sobe (`spring.jpa.hibernate.ddl-auto=update`).
Na primeira vez, com o banco vazio, ele também cadastra 3 clientes e 5 produtos de exemplo.

### 3. Rodar o sistema

Windows (PowerShell ou CMD):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux ou Mac:

```bash
./mvnw spring-boot:run
```

Ou pelo **IntelliJ**: abra a pasta do projeto e rode a classe `PromotoriaApplication`.

Depois abra **http://localhost:8080** no navegador (no celular, use o IP do computador na
mesma rede Wi-Fi: `http://<ip-do-computador>:8080`).

Se a porta 8080 já estiver ocupada por outro programa, rode em outra porta com a variável
`PORT` (ou troque `server.port` no `application.properties`):

```powershell
$env:PORT=8081; .\mvnw.cmd spring-boot:run
```

### 4. Rodar os testes

```bash
./mvnw test
```

## Testando o fluxo completo

> **Dados de exemplo:** o script [`banco/simulacao-semana-passada.sql`](banco/simulacao-semana-passada.sql)
> grava contagens com data da semana passada (apaga as contagens que existirem antes). Assim,
> a primeira contagem feita hoje já gera a sugestão de pedido. Com o Postgres do Docker no ar:
>
> ```powershell
> docker cp banco\simulacao-semana-passada.sql promotoria-postgres:/tmp/simulacao.sql
> docker exec promotoria-postgres psql -U postgres -d promotoria -f /tmp/simulacao.sql
> ```

1. Em **Clientes**, toque em **Contar estoque** no "Supermercado Bom Preço".
2. Preencha alguns produtos (ex.: Leite Integral 1L: 2 caixas e 6 unidades = 30 un) e **envie**.
3. A contagem aparece em **Envios**. Em **Sugestão de pedido**, o cliente aparece com o
   estoque atual e o aviso de que a venda começa na segunda contagem.
4. Conte o mesmo cliente de novo com números menores (ex.: Leite: 1 caixa e 6 unidades = 18 un).
5. A **Sugestão de pedido** mostra: vendeu 12, sugestão 6 un (com fator 2).
6. Em **Envios**, **edite** a última contagem: a sugestão é recalculada com os números novos.
7. Mude o **fator de giro** de um produto na sugestão e veja o pedido mudar.

## API

| Método | Endereço | O que faz |
|---|---|---|
| GET | `/api/clientes` | Lista os clientes |
| GET | `/api/clientes/{id}` | Busca um cliente |
| POST | `/api/clientes` | Cadastra (`{ "nome", "cnpj" }`) |
| PUT | `/api/clientes/{id}` | Altera |
| DELETE | `/api/clientes/{id}` | Exclui (só cliente que nunca foi contado) |
| GET/POST/PUT/DELETE | `/api/produtos...` | O mesmo para produtos (`{ "nome", "unidadesPorCaixa" }`) |
| GET | `/api/contagens` | Lista os envios, do mais novo para o mais velho |
| GET | `/api/contagens/{id}` | Busca um envio com os itens |
| POST | `/api/contagens` | Envia uma contagem (`{ "clienteId", "itens": [{ "produtoId", "caixas", "unidades" }] }`) |
| PUT | `/api/contagens/{id}` | Edita um envio (`{ "itens": [...] }`) |
| DELETE | `/api/contagens/{id}` | Exclui um envio |
| GET | `/api/sugestao/{clienteId}` | Sugestão de pedido do cliente |
| PUT | `/api/sugestao/{clienteId}/produtos/{produtoId}/fator` | Altera o fator de giro (`{ "fator": 2.5 }`) |

Os erros voltam como `{ "mensagem": "..." }`, com status 400 (regra de negócio) ou 404 (não encontrado).
