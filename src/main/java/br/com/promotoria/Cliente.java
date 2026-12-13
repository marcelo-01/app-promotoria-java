package br.com.promotoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** A loja onde o promotor conta o estoque. */
@Entity
@Table(name = "clientes")
public class Cliente extends Cadastro {

    /** Só os 14 dígitos, sem ponto, barra ou traço. É opcional. */
    @Column(length = 14)
    private String cnpj;

    /** Construtor vazio exigido pelo JPA. */
    public Cliente() {
    }

    public Cliente(String nome, String cnpj) {
        super(nome);
        setCnpj(cnpj);
    }

    @Override
    public String getTipo() {
        return "cliente";
    }

    @Override
    public void validar() {
        super.validar(); // regra do nome, que vem da classe mãe
        if (cnpj != null && cnpj.length() != 14) {
            throw new RegraDeNegocioException("O CNPJ precisa ter 14 dígitos.");
        }
    }

    public String getCnpj() {
        return cnpj;
    }

    /** Guarda só os números. CNPJ em branco vira null (cliente sem CNPJ). */
    public void setCnpj(String cnpj) {
        if (cnpj == null) {
            this.cnpj = null;
            return;
        }
        String somenteDigitos = cnpj.replaceAll("\\D", "");
        this.cnpj = somenteDigitos.isEmpty() ? null : somenteDigitos;
    }
}
