package br.com.estuda.apoioestudos.administracao.entity;

/** Ações registradas na auditoria administrativa. Novas ações entram aqui. */
public enum AcaoAdministrativa {
    CONTA_ADMINISTRATIVA_CRIADA,
    LOGIN_ADMINISTRATIVO,
    LOGIN_ADMINISTRATIVO_RECUSADO,
    /** Validação docente (#014, RN-014 e R4/R7). */
    DOCUMENTO_VALIDACAO_ABERTO,
    VALIDACAO_APROVADA,
    VALIDACAO_RECUSADA,
    DOCUMENTOS_VALIDACAO_EXCLUIDOS
}
