package br.com.estuda.apoioestudos.usuario.dto;

import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;

/**
 * Perfis que o cadastro público aceita. É um tipo separado de {@link TipoPerfil} para que um
 * perfil interno (ADMINISTRACAO) nunca seja atribuível pela API, nem enviando o campo à mão.
 */
public enum TipoCadastro {
    ESTUDANTE,
    PROFESSOR;

    public TipoPerfil perfil() {
        return TipoPerfil.valueOf(name());
    }
}
