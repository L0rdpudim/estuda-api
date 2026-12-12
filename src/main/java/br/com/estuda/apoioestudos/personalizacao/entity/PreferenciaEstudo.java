package br.com.estuda.apoioestudos.personalizacao.entity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/**
 * Preferências de estudo do estudante (#017, RN-017 a RN-019). A chave é o próprio usuário (1—1).
 * Ignorar não guarda respostas; responder de novo substitui todas (RN-019).
 */
@Entity
@Table(name = "tb_preferencia_estudo")
public class PreferenciaEstudo {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoQuestionario situacao;

    @Column(name = "ano_escolar_id")
    private Long anoEscolarId;

    @Column(name = "interesse_enem")
    private Boolean interesseEnem;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    @ElementCollection
    @CollectionTable(name = "tb_preferencia_disciplina", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "disciplina_id", nullable = false)
    private Set<Long> disciplinaIds = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "tb_preferencia_metodologia", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "metodologia", nullable = false, length = 30)
    private Set<Metodologia> metodologias = new LinkedHashSet<>();

    protected PreferenciaEstudo() {
    }

    public PreferenciaEstudo(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void responder(Long anoEscolarId, Set<Long> disciplinaIds, Set<Metodologia> metodologias, boolean interesseEnem) {
        this.situacao = SituacaoQuestionario.RESPONDIDO;
        this.anoEscolarId = anoEscolarId;
        this.interesseEnem = interesseEnem;
        this.disciplinaIds.clear();
        this.disciplinaIds.addAll(disciplinaIds);
        this.metodologias.clear();
        this.metodologias.addAll(metodologias);
        this.atualizadaEm = Instant.now();
    }

    public void ignorar() {
        this.situacao = SituacaoQuestionario.IGNORADO;
        this.atualizadaEm = Instant.now();
    }

    public Long getUsuarioId() { return usuarioId; }
    public SituacaoQuestionario getSituacao() { return situacao; }
    public Long getAnoEscolarId() { return anoEscolarId; }
    public Boolean getInteresseEnem() { return interesseEnem; }
    public Instant getAtualizadaEm() { return atualizadaEm; }
    public Set<Long> getDisciplinaIds() { return Set.copyOf(disciplinaIds); }
    public Set<Metodologia> getMetodologias() { return Set.copyOf(metodologias); }
}
