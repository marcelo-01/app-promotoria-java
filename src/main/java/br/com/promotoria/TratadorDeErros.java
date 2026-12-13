package br.com.promotoria;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Transforma as exceções em respostas que a tela entende:
 * { "mensagem": "texto do erro" }
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(NaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> naoEncontrado(NaoEncontradoException erro) {
        return Map.of("mensagem", erro.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> regraDeNegocio(RegraDeNegocioException erro) {
        return Map.of("mensagem", erro.getMessage());
    }

    /** O banco não deixa apagar um cliente ou produto que já está numa contagem. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> registroEmUso(DataIntegrityViolationException erro) {
        return Map.of("mensagem", "Não dá para excluir: este registro já foi usado em uma contagem.");
    }
}
