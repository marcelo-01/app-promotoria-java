-- =====================================================================
-- Simulação das contagens da semana passada
-- =====================================================================
-- A sugestão de pedido só aparece a partir da SEGUNDA contagem de um
-- cliente. Este script grava contagens com data da semana passada, para
-- que a contagem feita ao vivo na apresentação já gere a sugestão.
--
-- ATENÇÃO: apaga TODAS as contagens e fatores de giro antes de inserir
-- (clientes e produtos não são mexidos). Dá para rodar de novo quantas
-- vezes quiser, por exemplo depois de um ensaio.
--
-- As datas são relativas ao dia em que o script roda:
--   6 dias atrás (segunda, se hoje é domingo), 5 dias atrás e 3 dias atrás.
--
-- Como rodar (PowerShell, na pasta do projeto, com o Postgres do
-- docker-compose no ar):
--   docker cp banco\simulacao-semana-passada.sql promotoria-postgres:/tmp/simulacao.sql
--   docker exec promotoria-postgres psql -U postgres -d promotoria -f /tmp/simulacao.sql
-- =====================================================================

\set ON_ERROR_STOP on

BEGIN;

DELETE FROM itens_contagem;
DELETE FROM contagens;
DELETE FROM fatores_giro;

-- Supermercado Bom Preço: UMA contagem (6 dias atrás, 09:10).
-- É o cliente para contar ao vivo: a contagem de hoje fecha o ciclo.
WITH nova AS (
    INSERT INTO contagens (criado_em, data_contagem, cliente_id)
    SELECT current_date - 6 + time '09:10', current_date - 6 + time '09:10',
           (SELECT id FROM clientes WHERE nome = 'Supermercado Bom Preço')
    RETURNING id, data_contagem
)
INSERT INTO itens_contagem (criado_em, caixas, unidades, contagem_id, produto_id)
SELECT nova.data_contagem, v.caixas, v.unidades, nova.id, p.id
FROM nova
CROSS JOIN (VALUES ('IOGURTE 800G', 4, 3),     -- 4 cx x 8 + 3  = 35 un
                   ('MANTEIGA 500G', 2, 6))    -- 2 cx x 12 + 6 = 30 un
           AS v(produto, caixas, unidades)
JOIN produtos p ON p.nome = v.produto;

-- Mercado São José: DUAS contagens (6 e 3 dias atrás).
-- A sugestão de pedido deste cliente já aparece pronta.
WITH nova AS (
    INSERT INTO contagens (criado_em, data_contagem, cliente_id)
    SELECT current_date - 6 + time '14:30', current_date - 6 + time '14:30',
           (SELECT id FROM clientes WHERE nome = 'Mercado São José')
    RETURNING id, data_contagem
)
INSERT INTO itens_contagem (criado_em, caixas, unidades, contagem_id, produto_id)
SELECT nova.data_contagem, v.caixas, v.unidades, nova.id, p.id
FROM nova
CROSS JOIN (VALUES ('IOGURTE 800G', 3, 0),     -- 24 un
                   ('MANTEIGA 500G', 1, 8))    -- 20 un
           AS v(produto, caixas, unidades)
JOIN produtos p ON p.nome = v.produto;

WITH nova AS (
    INSERT INTO contagens (criado_em, data_contagem, cliente_id)
    SELECT current_date - 3 + time '15:00', current_date - 3 + time '15:00',
           (SELECT id FROM clientes WHERE nome = 'Mercado São José')
    RETURNING id, data_contagem
)
INSERT INTO itens_contagem (criado_em, caixas, unidades, contagem_id, produto_id)
SELECT nova.data_contagem, v.caixas, v.unidades, nova.id, p.id
FROM nova
CROSS JOIN (VALUES ('IOGURTE 800G', 1, 2),     -- 10 un -> vendeu 14
                   ('MANTEIGA 500G', 1, 4))    -- 16 un -> vendeu 4
           AS v(produto, caixas, unidades)
JOIN produtos p ON p.nome = v.produto;

-- Padaria Pão Quente: UMA contagem (5 dias atrás, 08:40).
WITH nova AS (
    INSERT INTO contagens (criado_em, data_contagem, cliente_id)
    SELECT current_date - 5 + time '08:40', current_date - 5 + time '08:40',
           (SELECT id FROM clientes WHERE nome = 'Padaria Pão Quente')
    RETURNING id, data_contagem
)
INSERT INTO itens_contagem (criado_em, caixas, unidades, contagem_id, produto_id)
SELECT nova.data_contagem, v.caixas, v.unidades, nova.id, p.id
FROM nova
CROSS JOIN (VALUES ('IOGURTE 800G', 0, 12),    -- 12 un
                   ('MANTEIGA 500G', 0, 6))    --  6 un
           AS v(produto, caixas, unidades)
JOIN produtos p ON p.nome = v.produto;

COMMIT;

-- Resumo do que ficou gravado
SELECT c.id AS envio,
       cl.nome AS cliente,
       to_char(c.data_contagem, 'DD/MM HH24:MI') AS data,
       p.nome AS produto,
       i.caixas,
       i.unidades,
       i.caixas * p.unidades_por_caixa + i.unidades AS total_un
FROM contagens c
JOIN clientes cl ON cl.id = c.cliente_id
JOIN itens_contagem i ON i.contagem_id = c.id
JOIN produtos p ON p.id = i.produto_id
ORDER BY c.data_contagem, p.nome;
