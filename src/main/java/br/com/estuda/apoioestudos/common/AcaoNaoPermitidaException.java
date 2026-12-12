package br.com.estuda.apoioestudos.common;

/** Usuário autenticado, mas a ação não vale para o perfil dele (403, com motivo). */
public class AcaoNaoPermitidaException extends RuntimeException {

    public AcaoNaoPermitidaException(String message) {
        super(message);
    }
}
