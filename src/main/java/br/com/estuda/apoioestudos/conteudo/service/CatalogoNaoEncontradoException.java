package br.com.estuda.apoioestudos.conteudo.service;

public class CatalogoNaoEncontradoException extends RuntimeException {

    public CatalogoNaoEncontradoException(String message) {
        super(message);
    }
}
