package br.com.promotoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Quantas vezes a venda o usuário quer ver no pedido de um produto numa loja.
 *
 *   1.0 = repõe só o que vendeu
 *   2.0 = dobra a cobertura (é o padrão)
 *   3.0 = o máximo
 *
 * Só existe linha nesta tabela quando o usuário mexe no fator. Produto sem
 * linha usa o PADRAO.
 */
@Entity
@Table(name = "fatores_giro",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cliente_id", "produto_id"}))
public class FatorGiro extends EntidadeBase {

    public static final double PADRAO = 2.0;
    public static final double MINIMO = 1.0;
    public static final double MAXIMO = 3.0;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    @Column(nullable = false)
    private double fator = PADRAO;

    /** Construtor vazio exigido pelo JPA. */
    public FatorGiro() {
    }

    public FatorGiro(Cliente cliente, Produto produto) {
        this.cliente = cliente;
        this.produto = produto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Produto getProduto() {
        return produto;
    }

    public double getFator() {
        return fator;
    }

    /** Aceita de 1 a 3 e guarda com uma casa decimal (2.35 vira 2.4). */
    public void setFator(double fator) {
        if (fator < MINIMO || fator > MAXIMO) {
            throw new RegraDeNegocioException("O fator de giro precisa ficar entre 1 e 3.");
        }
        this.fator = Math.round(fator * 10) / 10.0;
    }
}
