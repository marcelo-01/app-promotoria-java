package br.com.promotoria;

/**
 * Uma linha da sugestão de pedido: quanto pedir de um produto.
 *
 * Não é tabela no banco. É calculada na hora a partir das duas últimas
 * contagens do cliente, então editar um envio já muda a sugestão.
 */
public class ItemSugestao {

    private final Produto produto;
    private final Integer estoqueAnterior; // null quando o cliente só tem uma contagem
    private final int estoqueAtual;
    private final double fatorGiro;

    public ItemSugestao(Produto produto, Integer estoqueAnterior, int estoqueAtual, double fatorGiro) {
        this.produto = produto;
        this.estoqueAnterior = estoqueAnterior;
        this.estoqueAtual = estoqueAtual;
        this.fatorGiro = fatorGiro;
    }

    /**
     * vendido = estoque anterior − estoque atual
     *
     * Se der negativo, vale zero: o estoque subiu porque chegou mercadoria,
     * e isso não é venda.
     */
    public int getVendido() {
        if (estoqueAnterior == null) {
            return 0;
        }
        return Math.max(0, estoqueAnterior - estoqueAtual);
    }

    /**
     * sugestão = vendido × fator de giro − estoque atual
     *
     * Arredonda para cima, porque o pedido é em unidades inteiras.
     * Se o estoque já cobre a venda, a sugestão é zero.
     */
    public int getSugestao() {
        double conta = getVendido() * fatorGiro - estoqueAtual;
        if (conta <= 0) {
            return 0;
        }
        // O double erra na última casa (10 × 1.1 dá 11.000000000000002).
        // Sem descontar esse restinho, o ceil pediria 12 em vez de 11.
        return (int) Math.ceil(conta - 0.0001);
    }

    public Produto getProduto() {
        return produto;
    }

    public Integer getEstoqueAnterior() {
        return estoqueAnterior;
    }

    public int getEstoqueAtual() {
        return estoqueAtual;
    }

    public double getFatorGiro() {
        return fatorGiro;
    }
}
