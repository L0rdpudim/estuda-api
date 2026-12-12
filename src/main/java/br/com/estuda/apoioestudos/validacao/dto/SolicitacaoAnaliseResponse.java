package br.com.estuda.apoioestudos.validacao.dto;

import java.time.Instant;
import java.util.List;

import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.validacao.entity.MotivoRecusa;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;

/** Solicitação vista pela equipe (só na instância administrativa). O conteúdo sai só pelo download. */
public record SolicitacaoAnaliseResponse(Long id, Long professorId, String professor, String email,
    TipoDocumento tipoDocumento, SituacaoSolicitacao situacao, Instant enviadaEm, Instant analisadaEm,
    Long analisadaPor, MotivoRecusa motivoRecusa, String observacao, Instant documentosExcluidosEm,
    List<DocumentoValidacaoResponse> documentos) {

    public static SolicitacaoAnaliseResponse de(SolicitacaoValidacao s, Usuario professor,
        List<DocumentoValidacaoResponse> documentos) {
        return new SolicitacaoAnaliseResponse(s.getId(), s.getProfessorId(), professor.getNome(),
            professor.getEmail(), s.getTipoDocumento(), s.getSituacao(), s.getEnviadaEm(), s.getAnalisadaEm(),
            s.getAnalisadaPor(), s.getMotivoRecusa(), s.getObservacao(), s.getDocumentosExcluidosEm(),
            documentos);
    }
}
