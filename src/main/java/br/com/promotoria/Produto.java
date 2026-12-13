package br.com.promotoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Um produto que o promotor conta na loja. */
@Entity
@Table(name = "produtos")
public class Produto extends Cadastro {

    /**
     * Quantas unidades vêm numa caixa. O promotor conta "2 caixas e 5 unidades",
     * e é este número que transforma as caixas em unidades.
     * Produto vendido só avulso fica com 1.
     */
    @Column(nullable = false)
    private int unidadesPorCaixa = 1;

    /** Construtor vazio exigido pelo JPA. */
    public Produto() {
    }

    public Produto(String nome, int unidadesPorCaixa) {
        super(nome);
        this.unidadesPorCaixa = unidadesPorCaixa;
    }

    @Override
    public String getTipo() {
        return "produto";
    }

    @Override
    public void validar() {
        super.validar(); // regra do nome, que vem da classe mãe
        if (unidadesPorCaixa < 1) {
            throw new RegraDeNegocioException("A caixa precisa ter pelo menos 1 unidade.");
        }
    }

    public int getUnidadesPorCaixa() {
        return unidadesPorCaixa;
    }

    public void setUnidadesPorCaixa(int unidadesPorCaixa) {
        this.unidadesPorCaixa = unidadesPorCaixa;
    }
}
