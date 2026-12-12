package br.com.estuda.apoioestudos.usuario.entity;

/**
 * Tipos de perfil da plataforma. ADMINISTRACAO é interno (RN-036): não pode ser escolhido no
 * cadastro público (que usa {@code TipoCadastro}) e não autentica na API pública.
 */
public enum TipoPerfil {
    ESTUDANTE,
    PROFESSOR,
    ADMINISTRACAO
}
