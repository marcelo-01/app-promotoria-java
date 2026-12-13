package br.com.promotoria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A sugestão de pedido de um cliente, montada com as duas últimas contagens.
 *
 *   vendido  = estoque anterior − estoque atual
 *   sugestão = vendido × fator de giro − estoque atual
 *
 * Com uma contagem só ainda não dá para saber quanto vendeu: os produtos
 * aparecem com o estoque atual e sugestão zero até chegar a segunda.
 */
public class SugestaoPedido {

    private final Cliente cliente;
    private final LocalDateTime dataContagemAtual;
    private final LocalDateTime dataContagemAnterior;
    private final List<ItemSugestao> itens = new ArrayList<>();

    /**
     * @param ultimasContagens as contagens mais recentes do cliente, da mais nova
     *                         para a mais velha (pode vir vazia, com uma ou com duas)
     * @param fatores          os fatores de giro que o usuário já ajustou neste cliente
     */
    public SugestaoPedido(Cliente cliente, List<Contagem> ultimasContagens, List<FatorGiro> fatores) {
        this.cliente = cliente;

        Contagem atual = ultimasContagens.size() > 0 ? ultimasContagens.get(0) : null;
        Contagem anterior = ultimasContagens.size() > 1 ? ultimasContagens.get(1) : null;

        this.dataContagemAtual = atual == null ? null : atual.getDataContagem();
        this.dataContagemAnterior = anterior == null ? null : anterior.getDataContagem();

        if (atual == null) {
            return; // cliente nunca foi contado: não há o que sugerir
        }

        // Os produtos que aparecem em qualquer uma das duas contagens.
        // Produto que ficou de fora de uma delas conta como zero nela.
        Set<Produto> produtos = new LinkedHashSet<>(atual.produtosContados());
        if (anterior != null) {
            produtos.addAll(anterior.produtosContados());
        }

        for (Produto produto : produtos) {
            Integer estoqueAnterior = anterior == null ? null : anterior.estoqueDoProduto(produto);
            int estoqueAtual = atual.estoqueDoProduto(produto);
            double fator = fatorDoProduto(produto, fatores);
            itens.add(new ItemSugestao(produto, estoqueAnterior, estoqueAtual, fator));
        }

        itens.sort(Comparator.comparing(item -> item.getProduto().getNome(), String.CASE_INSENSITIVE_ORDER));
    }

    /** O fator que o usuário escolheu para o produto, ou o padrão (2.0). */
    private double fatorDoProduto(Produto produto, List<FatorGiro> fatores) {
        for (FatorGiro fatorGiro : fatores) {
            if (fatorGiro.getProduto().equals(produto)) {
                return fatorGiro.getFator();
            }
        }
        return FatorGiro.PADRAO;
    }

    /** Soma das sugestões de todos os produtos. */
    public int getTotalDeUnidades() {
        int total = 0;
        for (ItemSugestao item : itens) {
            total += item.getSugestao();
        }
        return total;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataContagemAtual() {
        return dataContagemAtual;
    }

    public LocalDateTime getDataContagemAnterior() {
        return dataContagemAnterior;
    }

    public List<ItemSugestao> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
