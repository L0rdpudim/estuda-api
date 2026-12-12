package br.com.estuda.apoioestudos.atividade.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Resposta verificada dentro de uma tentativa, com a correção do momento (RN-027). Imutável. */
@Entity
@Immutable
@Table(name = "tb_resposta_tentativa")
public class RespostaTentativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tentativa_id", nullable = false)
    private Long tentativaId;

    @Column(name = "questao_id", nullable = false)
    private Long questaoId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "resposta", nullable = false)
    private String resposta;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "correcao", nullable = false)
    private String correcao;

    @Column(name = "correta", nullable = false)
    private boolean correta;

    @Column(name = "nota", nullable = false, precision = 3, scale = 2)
    private BigDecimal nota;

    @Column(name = "verificada_em", nullable = false)
    private Instant verificadaEm;

    protected RespostaTentativa() {
    }

    public RespostaTentativa(Long tentativaId, Long questaoId, String resposta, String correcao, boolean correta,
        BigDecimal nota) {
        this.tentativaId = tentativaId;
        this.questaoId = questaoId;
        this.resposta = resposta;
        this.correcao = correcao;
        this.correta = correta;
        this.nota = nota;
        this.verificadaEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getTentativaId() {
        return tentativaId;
    }

    public Long getQuestaoId() {
        return questaoId;
    }

    public String getResposta() {
        return resposta;
    }

    public String getCorrecao() {
        return correcao;
    }

    public boolean isCorreta() {
        return correta;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public Instant getVerificadaEm() {
        return verificadaEm;
    }
}
