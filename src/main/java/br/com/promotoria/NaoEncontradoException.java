package br.com.promotoria;

/** Um tipo mais específico de erro de regra: o registro pedido não existe (vira 404). */
public class NaoEncontradoException extends RegraDeNegocioException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
