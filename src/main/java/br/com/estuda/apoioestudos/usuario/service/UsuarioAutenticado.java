package br.com.estuda.apoioestudos.usuario.service;

import br.com.estuda.apoioestudos.common.AcaoNaoPermitidaException;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;

public record UsuarioAutenticado(
    Long id,
    String email,
    TipoPerfil tipoPerfil,
    StatusValidacaoProfessor statusValidacaoProfessor
) {

    /** Recursos que guardam dados do estudante (tentativas, progresso, preferências): os demais perfis recebem 403 (RN-039). */
    public void exigirEstudante(String motivo) {
        if (tipoPerfil != TipoPerfil.ESTUDANTE) {
            throw new AcaoNaoPermitidaException(motivo);
        }
    }
}
