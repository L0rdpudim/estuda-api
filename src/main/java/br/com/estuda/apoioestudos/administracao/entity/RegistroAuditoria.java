package br.com.estuda.apoioestudos.administracao.entity;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Registro de auditoria administrativa (RN-011, RN-014). Imutável: o Hibernate não gera UPDATE
 * e um gatilho no banco recusa UPDATE e DELETE. Nunca é exposto pela API pública (RN-036).
 */
@Entity
@Immutable
@Table(name = "tb_auditoria_administrativa")
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Administrador que agiu; nulo quando a ação vem de script interno. */
    @Column(name = "responsavel_id")
    private Long responsavelId;

    @Enumerated(EnumType.STRING)
    @Column(name = "acao", nullable = false, length = 40)
    private AcaoAdministrativa acao;

    @Column(name = "alvo_id")
    private Long alvoId;

    @Column(name = "detalhe", length = 500)
    private String detalhe;

    @Column(name = "registrado_em", nullable = false)
    private Instant registradoEm;

    protected RegistroAuditoria() {
        // Construtor exigido pelo JPA.
    }

    public RegistroAuditoria(Long responsavelId, AcaoAdministrativa acao, Long alvoId, String detalhe) {
        this.responsavelId = responsavelId;
        this.acao = Objects.requireNonNull(acao, "A ação é obrigatória.");
        this.alvoId = alvoId;
        this.detalhe = detalhe;
        this.registradoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Long getResponsavelId() { return responsavelId; }
    public AcaoAdministrativa getAcao() { return acao; }
    public Long getAlvoId() { return alvoId; }
    public String getDetalhe() { return detalhe; }
    public Instant getRegistradoEm() { return registradoEm; }
}
