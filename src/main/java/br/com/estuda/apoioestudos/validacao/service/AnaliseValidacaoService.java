package br.com.estuda.apoioestudos.validacao.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.validacao.dto.RecusaRequest;
import br.com.estuda.apoioestudos.validacao.dto.SolicitacaoAnaliseResponse;
import br.com.estuda.apoioestudos.validacao.entity.DocumentoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import br.com.estuda.apoioestudos.validacao.repository.DocumentoValidacaoRepository;
import br.com.estuda.apoioestudos.validacao.repository.SolicitacaoValidacaoRepository;

/**
 * Lado da equipe (só na instância administrativa): analisa, abre documentos, decide e apaga o que venceu.
 * Toda decisão e toda abertura de documento vão para a auditoria com o responsável (RN-014, R4).
 */
@Service
@Profile("admin")
public class AnaliseValidacaoService {

    /** Documento aberto: o conteúdo original e o tipo para o download. */
    public record Arquivo(byte[] conteudo, String tipoConteudo) {}

    private final SolicitacaoValidacaoRepository solicitacoes;
    private final DocumentoValidacaoRepository documentos;
    private final UsuarioRepository usuarios;
    private final RegistroAuditoriaRepository auditoria;
    private final CifraDeDocumentos cifra;
    private final Duration retencao;

    public AnaliseValidacaoService(SolicitacaoValidacaoRepository solicitacoes,
        DocumentoValidacaoRepository documentos, UsuarioRepository usuarios, RegistroAuditoriaRepository auditoria,
        CifraDeDocumentos cifra, @Value("${app.documentos.retencao:P30D}") Duration retencao) {
        this.solicitacoes = solicitacoes;
        this.documentos = documentos;
        this.usuarios = usuarios;
        this.auditoria = auditoria;
        this.cifra = cifra;
        this.retencao = retencao;
    }

    /** Até 100 por situação, das mais antigas para as mais novas (a fila começa pela pendente mais antiga). */
    @Transactional(readOnly = true)
    public List<SolicitacaoAnaliseResponse> listar(SituacaoSolicitacao situacao) {
        var lista = solicitacoes.findBySituacaoOrderByEnviadaEmAsc(situacao, Limit.of(100));
        Map<Long, Usuario> professores = usuarios.findAllById(lista.stream().map(SolicitacaoValidacao::getProfessorId)
            .distinct().toList()).stream().collect(Collectors.toMap(Usuario::getId, Function.identity()));
        var porSolicitacao = documentos.findBySolicitacaoIdInOrderById(
            lista.stream().map(SolicitacaoValidacao::getId).toList()).stream()
            .collect(Collectors.groupingBy(DocumentoValidacao::getSolicitacaoId));
        return lista.stream().map(s -> SolicitacaoAnaliseResponse.de(s, professores.get(s.getProfessorId()),
            porSolicitacao.getOrDefault(s.getId(), List.of()))).toList();
    }

    @Transactional(readOnly = true)
    public SolicitacaoAnaliseResponse detalhar(Long id) {
        return resposta(buscar(id));
    }

    /** Download autenticado (R4); cada abertura fica na auditoria. */
    @Transactional
    public Arquivo abrir(Long administradorId, Long solicitacaoId, Long documentoId) {
        var documento = documentos.findByIdAndSolicitacaoId(documentoId, solicitacaoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Documento não encontrado."));
        if (!documento.isDisponivel()) {
            throw new RecursoNaoEncontradoException("O documento já foi excluído (RN-016).");
        }
        byte[] conteudo = cifra.decifrar(new CifraDeDocumentos.Cifrado(documento.getChaveCifrada(),
            documento.getConteudoCifrado()), documento.getHashSha256());
        auditoria.save(new RegistroAuditoria(administradorId, AcaoAdministrativa.DOCUMENTO_VALIDACAO_ABERTO,
            solicitacaoId, "Documento " + documentoId));
        return new Arquivo(conteudo, documento.getTipoConteudo());
    }

    @Transactional
    public SolicitacaoAnaliseResponse aprovar(Long administradorId, Long id) {
        var solicitacao = travar(id);
        solicitacao.aprovar(administradorId);
        return decidir(solicitacao, StatusValidacaoProfessor.VALIDADO, AcaoAdministrativa.VALIDACAO_APROVADA, null);
    }

    @Transactional
    public SolicitacaoAnaliseResponse recusar(Long administradorId, Long id, RecusaRequest recusa) {
        var solicitacao = travar(id);
        solicitacao.recusar(administradorId, recusa.motivo(), recusa.observacao());
        return decidir(solicitacao, StatusValidacaoProfessor.REJEITADO, AcaoAdministrativa.VALIDACAO_RECUSADA,
            "Motivo: " + recusa.motivo());
    }

    /**
     * Rotina diária (R7): apaga o conteúdo das solicitações decididas há mais que a retenção (30 dias) e
     * registra cada exclusão. Os backups seguem a própria rotação (até 30 dias).
     */
    @Scheduled(cron = "${app.documentos.exclusao-cron:0 30 3 * * *}")
    @Transactional
    public int excluirVencidos() {
        var vencidas = solicitacoes.comRetencaoVencida(Instant.now().minus(retencao));
        for (var solicitacao : vencidas) {
            solicitacao.registrarExclusaoDosDocumentos();
            int apagados = documentos.apagarConteudo(solicitacao.getId());
            auditoria.save(new RegistroAuditoria(null, AcaoAdministrativa.DOCUMENTOS_VALIDACAO_EXCLUIDOS,
                solicitacao.getId(), apagados + " documento(s); fim da retenção de " + retencao.toDays() + " dias (RN-016)"));
        }
        return vencidas.size();
    }

    private SolicitacaoAnaliseResponse decidir(SolicitacaoValidacao solicitacao, StatusValidacaoProfessor status,
        AcaoAdministrativa acao, String detalhe) {
        var professor = professor(solicitacao);
        professor.getPerfil().atualizarStatusValidacaoProfessor(status);
        auditoria.save(new RegistroAuditoria(solicitacao.getAnalisadaPor(), acao, solicitacao.getId(), detalhe));
        return SolicitacaoAnaliseResponse.de(solicitacao, professor,
            documentos.findBySolicitacaoIdOrderById(solicitacao.getId()));
    }

    private SolicitacaoAnaliseResponse resposta(SolicitacaoValidacao solicitacao) {
        return SolicitacaoAnaliseResponse.de(solicitacao, professor(solicitacao),
            documentos.findBySolicitacaoIdOrderById(solicitacao.getId()));
    }

    private Usuario professor(SolicitacaoValidacao solicitacao) {
        return usuarios.findComPerfilById(solicitacao.getProfessorId()).orElseThrow();
    }

    private SolicitacaoValidacao buscar(Long id) {
        return solicitacoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada."));
    }

    private SolicitacaoValidacao travar(Long id) {
        return solicitacoes.travar(id).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada."));
    }
}
