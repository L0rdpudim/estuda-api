package br.com.estuda.apoioestudos.validacao.entity;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.DynamicUpdate;

import br.com.estuda.apoioestudos.common.ConflitoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Pedido de validação docente (#014). {@code @DynamicUpdate}: o UPDATE leva só as colunas alteradas,
 * porque cada usuário de banco só pode alterar as suas (o professor cancela; a equipe decide).
 */
@Entity
@DynamicUpdate
@Table(name = "tb_solicitacao_validacao")
public class SolicitacaoValidacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "professor_id", nullable = false, updatable = false)
    private Long professorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, updatable = false, length = 30)
    private TipoDocumento tipoDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoSolicitacao situacao;

    @Column(name = "enviada_em", nullable = false, updatable = false)
    private Instant enviadaEm;

    @Column(name = "analisada_em")
    private Instant analisadaEm;

    @Column(name = "analisada_por")
    private Long analisadaPor;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_recusa", length = 30)
    private MotivoRecusa motivoRecusa;

    @Column(name = "observacao", length = 500)
    private String observacao;

    @Column(name = "documentos_excluidos_em")
    private Instant documentosExcluidosEm;

    protected SolicitacaoValidacao() {}

    public SolicitacaoValidacao(Long professorId, TipoDocumento tipoDocumento) {
        this.professorId = Objects.requireNonNull(professorId);
        this.tipoDocumento = Objects.requireNonNull(tipoDocumento, "Informe o tipo do documento.");
        this.situacao = SituacaoSolicitacao.PENDENTE;
        this.enviadaEm = Instant.now();
    }

    public void cancelar() {
        exigirPendente();
        situacao = SituacaoSolicitacao.CANCELADA;
        documentosExcluidosEm = Instant.now();
    }

    public void aprovar(Long administradorId) {
        decidir(SituacaoSolicitacao.APROVADA, administradorId);
    }

    public void recusar(Long administradorId, MotivoRecusa motivo, String observacao) {
        Objects.requireNonNull(motivo, "Informe o motivo da recusa.");
        String texto = observacao == null || observacao.isBlank() ? null : observacao.strip();
        if (motivo == MotivoRecusa.OUTRO && texto == null) {
            throw new IllegalArgumentException("Explique o motivo na observação.");
        }
        decidir(SituacaoSolicitacao.RECUSADA, administradorId);
        this.motivoRecusa = motivo;
        this.observacao = texto;
    }

    /** Fim da retenção (R5): os documentos foram apagados. */
    public void registrarExclusaoDosDocumentos() {
        documentosExcluidosEm = Instant.now();
    }

    private void decidir(SituacaoSolicitacao decisao, Long administradorId) {
        exigirPendente();
        situacao = decisao;
        analisadaPor = Objects.requireNonNull(administradorId);
        analisadaEm = Instant.now();
    }

    private void exigirPendente() {
        if (situacao != SituacaoSolicitacao.PENDENTE) {
            throw new ConflitoException("A solicitação já foi " + situacao.name().toLowerCase() + ".");
        }
    }

    public Long getId() { return id; }
    public Long getProfessorId() { return professorId; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public SituacaoSolicitacao getSituacao() { return situacao; }
    public Instant getEnviadaEm() { return enviadaEm; }
    public Instant getAnalisadaEm() { return analisadaEm; }
    public Long getAnalisadaPor() { return analisadaPor; }
    public MotivoRecusa getMotivoRecusa() { return motivoRecusa; }
    public String getObservacao() { return observacao; }
    public Instant getDocumentosExcluidosEm() { return documentosExcluidosEm; }
}
