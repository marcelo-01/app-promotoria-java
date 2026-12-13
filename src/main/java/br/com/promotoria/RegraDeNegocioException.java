package br.com.promotoria;

/**
 * Erro de regra do sistema, como "Informe o nome do cliente".
 * A mensagem é escrita para o usuário: o TratadorDeErros a devolve para a tela.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
