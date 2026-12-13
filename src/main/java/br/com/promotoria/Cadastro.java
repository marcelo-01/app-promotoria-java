package br.com.promotoria;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * O que um cliente e um produto têm em comum: os dois são cadastros com nome.
 *
 * Cada filha diz o seu tipo (getTipo) e completa a validação com as regras
 * dela (validar). Quem chama "cadastro.validar()" não precisa saber se é um
 * cliente ou um produto: o Java chama a versão certa (POLIMORFISMO).
 */
@MappedSuperclass
public abstract class Cadastro extends EntidadeBase {

    @Column(nullable = false, length = 120)
    private String nome;

    public Cadastro() {
    }

    public Cadastro(String nome) {
        setNome(nome);
    }

    /** "cliente" ou "produto" — usado nas mensagens de erro. */
    public abstract String getTipo();

    /** Confere se o cadastro pode ser salvo. As filhas acrescentam as regras delas. */
    public void validar() {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do " + getTipo() + ".");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    @Override
    public String toString() {
        return getTipo() + ": " + nome;
    }
}
