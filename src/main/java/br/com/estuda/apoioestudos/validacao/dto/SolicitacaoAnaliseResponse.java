package br.com.estuda.apoioestudos.validacao.dto;

import java.time.Instant;
import java.util.List;

import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.validacao.entity.DocumentoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.MotivoRecusa;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;

/** Solicitação vista pela equipe (só na instância administrativa). O conteúdo sai só pelo download. */
public record SolicitacaoAnaliseResponse(Long id, Long professorId, String professor, String email,
    TipoDocumento tipoDocumento, SituacaoSolicitacao situacao, Instant enviadaEm, Instant analisadaEm,
    Long analisadaPor, MotivoRecusa motivoRecusa, String observacao, Instant documentosExcluidosEm,
    List<Documento> documentos) {

    /** {@code disponivel} é falso depois da exclusão: ficam só os metadados (R6). */
    public record Documento(Long id, String tipoConteudo, int tamanho, String hashSha256, boolean disponivel) {
        static Documento de(DocumentoValidacao d) {
            return new Documento(d.getId(), d.getTipoConteudo(), d.getTamanho(), d.getHashSha256(), d.isDisponivel());
        }
    }

    public static SolicitacaoAnaliseResponse de(SolicitacaoValidacao s, Usuario professor,
        List<DocumentoValidacao> documentos) {
        return new SolicitacaoAnaliseResponse(s.getId(), s.getProfessorId(), professor.getNome(),
            professor.getEmail(), s.getTipoDocumento(), s.getSituacao(), s.getEnviadaEm(), s.getAnalisadaEm(),
            s.getAnalisadaPor(), s.getMotivoRecusa(), s.getObservacao(), s.getDocumentosExcluidosEm(),
            documentos.stream().map(Documento::de).toList());
    }
}
