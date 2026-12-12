package br.com.estuda.apoioestudos.validacao.entity;

/** Só sai de PENDENTE uma vez (gatilho da V12). */
public enum SituacaoSolicitacao {
    PENDENTE,
    APROVADA,
    RECUSADA,
    CANCELADA
}
