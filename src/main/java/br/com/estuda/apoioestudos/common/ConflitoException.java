package br.com.estuda.apoioestudos.common;

/** A operação conflita com o estado atual do recurso (409). */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String message) {
        super(message);
    }
}
