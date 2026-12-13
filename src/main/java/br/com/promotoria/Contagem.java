package br.com.promotoria;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Uma contagem de estoque que o promotor enviou para um cliente.
 *
 * A contagem é dona dos seus itens (COMPOSIÇÃO): os itens são criados,
 * alterados e apagados sempre por aqui, nunca de fora. Por isso a lista
 * de itens não tem setter e o getter devolve uma lista que não pode ser
 * alterada (ENCAPSULAMENTO).
 */
@Entity
@Table(name = "contagens")
public class Contagem extends EntidadeBase {

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDateTime dataContagem;

    /** Preenchida quando o usuário corrige o envio na tela de envios. */
    private LocalDateTime editadaEm;

    @OneToMany(mappedBy = "contagem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemContagem> itens = new ArrayList<>();

    /** Construtor vazio exigido pelo JPA. */
    public Contagem() {
    }

    public Contagem(Cliente cliente) {
        this.cliente = cliente;
        this.dataContagem = LocalDateTime.now();
    }

    /**
     * Registra quanto foi contado de um produto.
     * Se o produto já está na contagem, só troca os números.
     */
    public void informarQuantidade(Produto produto, int caixas, int unidades) {
        ItemContagem item = buscarItem(produto);
        if (item == null) {
            item = new ItemContagem(this, produto);
            itens.add(item);
        }
        item.setCaixas(caixas);
        item.setUnidades(unidades);
    }

    /** Ao editar um envio: tira da contagem os produtos que não vieram na lista. */
    public void manterSomente(Collection<Produto> produtos) {
        itens.removeIf(item -> !produtos.contains(item.getProduto()));
    }

    public void marcarComoEditada() {
        editadaEm = LocalDateTime.now();
    }

    /** Quantas unidades havia do produto. Produto que não foi contado vale zero. */
    public int estoqueDoProduto(Produto produto) {
        ItemContagem item = buscarItem(produto);
        return item == null ? 0 : item.getTotalUnidades();
    }

    /** Os produtos que aparecem nesta contagem. */
    public List<Produto> produtosContados() {
        List<Produto> produtos = new ArrayList<>();
        for (ItemContagem item : itens) {
            produtos.add(item.getProduto());
        }
        return produtos;
    }

    public int getQuantidadeDeProdutos() {
        return itens.size();
    }

    public int getTotalDeUnidades() {
        int total = 0;
        for (ItemContagem item : itens) {
            total += item.getTotalUnidades();
        }
        return total;
    }

    public boolean isEditada() {
        return editadaEm != null;
    }

    private ItemContagem buscarItem(Produto produto) {
        for (ItemContagem item : itens) {
            if (item.getProduto().equals(produto)) {
                return item;
            }
        }
        return null;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataContagem() {
        return dataContagem;
    }

    public LocalDateTime getEditadaEm() {
        return editadaEm;
    }

    public List<ItemContagem> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
