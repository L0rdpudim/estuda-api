package br.com.estuda.apoioestudos.validacao.dto;

import java.time.Instant;

import br.com.estuda.apoioestudos.validacao.entity.MotivoRecusa;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;

/** O que o professor vê da própria solicitação: o motivo da recusa, nunca quem analisou (R8). */
public record SolicitacaoValidacaoResponse(Long id, TipoDocumento tipoDocumento, SituacaoSolicitacao situacao,
    long documentos, Instant enviadaEm, Instant analisadaEm, MotivoRecusa motivoRecusa, String observacao,
    boolean documentosExcluidos) {

    public static SolicitacaoValidacaoResponse de(SolicitacaoValidacao s, long documentos) {
        return new SolicitacaoValidacaoResponse(s.getId(), s.getTipoDocumento(), s.getSituacao(), documentos,
            s.getEnviadaEm(), s.getAnalisadaEm(), s.getMotivoRecusa(), s.getObservacao(),
            s.getDocumentosExcluidosEm() != null);
    }
}
