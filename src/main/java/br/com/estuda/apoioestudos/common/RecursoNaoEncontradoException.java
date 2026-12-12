package br.com.estuda.apoioestudos.common;

/** Recurso inexistente ou não publicado: responde 404 sem revelar qual dos dois (RN-037). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String message) {
        super(message);
    }
}
