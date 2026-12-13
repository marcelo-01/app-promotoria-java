package br.com.promotoria;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testa as regras do sistema sem precisar do banco de dados. */
class SugestaoPedidoTest {

    private final Cliente cliente = new Cliente("Mercado Teste", null);
    private final Produto leite = new Produto("Leite Integral 1L", 12);
    private final Produto queijo = new Produto("Queijo Mussarela 500g", 10);

    @Test
    void totalDoItemJuntaCaixasEUnidades() {
        Contagem contagem = new Contagem(cliente);
        contagem.informarQuantidade(leite, 2, 5);

        assertEquals(29, contagem.estoqueDoProduto(leite)); // 2 × 12 + 5
        assertEquals(0, contagem.estoqueDoProduto(queijo)); // não contado = zero
    }

    @Test
    void vendidoEhEstoqueAnteriorMenosAtual() {
        Contagem anterior = contagem(leite, 30);
        Contagem atual = contagem(leite, 18);

        ItemSugestao item = sugestao(atual, anterior).getItens().get(0);

        assertEquals(12, item.getVendido());  // 30 − 18
        assertEquals(6, item.getSugestao());  // 12 × 2.0 − 18
    }

    @Test
    void estoqueQueSubiuNaoEhVenda() {
        ItemSugestao item = sugestao(contagem(leite, 10), contagem(leite, 4)).getItens().get(0);

        assertEquals(0, item.getVendido());
        assertEquals(0, item.getSugestao());
    }

    @Test
    void comUmaContagemSoNaoHaVenda() {
        SugestaoPedido sugestao = new SugestaoPedido(cliente, List.of(contagem(leite, 18)), List.of());
        ItemSugestao item = sugestao.getItens().get(0);

        assertNull(sugestao.getDataContagemAnterior());
        assertNull(item.getEstoqueAnterior());
        assertEquals(18, item.getEstoqueAtual());
        assertEquals(0, item.getSugestao());
    }

    @Test
    void produtoQueSumiuDaContagemAtualContaComoZero() {
        Contagem anterior = contagem(queijo, 10);
        Contagem atual = new Contagem(cliente); // contou nada

        ItemSugestao item = sugestao(atual, anterior).getItens().get(0);

        assertEquals(10, item.getVendido());
        assertEquals(20, item.getSugestao()); // 10 × 2.0 − 0
    }

    @Test
    void fatorDeGiroDoUsuarioEntraNaConta() {
        FatorGiro fator = new FatorGiro(cliente, leite);
        fator.setFator(1.1);

        SugestaoPedido sugestao = new SugestaoPedido(cliente,
                List.of(contagem(leite, 0), contagem(leite, 10)), List.of(fator));

        // 10 × 1.1 − 0 = 11 (o double daria 11.000000000000002 e o ceil, 12)
        assertEquals(11, sugestao.getItens().get(0).getSugestao());
    }

    @Test
    void fatorForaDaFaixaEhRecusado() {
        FatorGiro fator = new FatorGiro(cliente, leite);
        assertThrows(RegraDeNegocioException.class, () -> fator.setFator(3.5));
        assertThrows(RegraDeNegocioException.class, () -> fator.setFator(0.5));
    }

    @Test
    void validacaoUsaATipoDeCadastroCerto() {
        Cadastro semNome = new Produto("  ", 12);
        RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class, semNome::validar);
        assertTrue(erro.getMessage().contains("produto"));

        Cadastro cnpjCurto = new Cliente("Loja", "123");
        assertThrows(RegraDeNegocioException.class, cnpjCurto::validar);
    }

    private Contagem contagem(Produto produto, int unidades) {
        Contagem contagem = new Contagem(cliente);
        contagem.informarQuantidade(produto, 0, unidades);
        return contagem;
    }

    private SugestaoPedido sugestao(Contagem atual, Contagem anterior) {
        return new SugestaoPedido(cliente, List.of(atual, anterior), List.of());
    }
}
