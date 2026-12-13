package br.com.promotoria;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Uma linha da contagem: quanto havia de um produto na loja.
 *
 * O promotor digita em dois campos, porque a loja costuma ter caixas
 * fechadas E unidades soltas do mesmo produto ("2 caixas e 5 unidades").
 */
@Entity
@Table(name = "itens_contagem",
        uniqueConstraints = @UniqueConstraint(columnNames = {"contagem_id", "produto_id"}))
public class ItemContagem extends EntidadeBase {

    @JsonIgnore // sem isso o JSON entraria num laço: contagem -> item -> contagem...
    @ManyToOne(optional = false)
    @JoinColumn(name = "contagem_id")
    private Contagem contagem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    private int caixas;
    private int unidades;

    /** Construtor vazio exigido pelo JPA. */
    public ItemContagem() {
    }

    public ItemContagem(Contagem contagem, Produto produto) {
        this.contagem = contagem;
        this.produto = produto;
    }

    /**
     * O total em unidades: caixas × unidades por caixa + unidades soltas.
     * É calculado na hora com o cadastro atual do produto, então corrigir as
     * unidades por caixa do produto corrige também as contagens antigas.
     */
    public int getTotalUnidades() {
        return caixas * produto.getUnidadesPorCaixa() + unidades;
    }

    public Contagem getContagem() {
        return contagem;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getCaixas() {
        return caixas;
    }

    public void setCaixas(int caixas) {
        if (caixas < 0) {
            throw new RegraDeNegocioException("A quantidade de caixas não pode ser negativa.");
        }
        this.caixas = caixas;
    }

    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        if (unidades < 0) {
            throw new RegraDeNegocioException("A quantidade de unidades não pode ser negativa.");
        }
        this.unidades = unidades;
    }
}
