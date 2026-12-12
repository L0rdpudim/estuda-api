package br.com.estuda.apoioestudos.atividade.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

/**
 * Uma realização de atividade por um estudante; é a própria sessão (RN-027). Guarda as
 * questões apresentadas na ordem e, ao finalizar, o resultado. Depois disso não muda mais
 * (gatilhos da V10). Vínculos por ID: a tentativa não navega por outros módulos.
 */
@Entity
@Table(name = "tb_tentativa")
public class Tentativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudante_id", nullable = false, updatable = false)
    private Long estudanteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20, updatable = false)
    private TipoAtividade tipo;

    @Column(name = "aula_id", updatable = false)
    private Long aulaId;

    @Column(name = "disciplina_id", updatable = false)
    private Long disciplinaId;

    @Column(name = "iniciada_em", nullable = false, updatable = false)
    private Instant iniciadaEm;

    @Column(name = "finalizada_em")
    private Instant finalizadaEm;

    @Column(name = "acertos")
    private Integer acertos;

    @Column(name = "total")
    private Integer total;

    @Column(name = "nota", precision = 3, scale = 2)
    private BigDecimal nota;

    @ElementCollection
    @CollectionTable(name = "tb_tentativa_questao", joinColumns = @JoinColumn(name = "tentativa_id"))
    @OrderColumn(name = "posicao")
    @Column(name = "questao_id", nullable = false)
    private List<Long> questoes = new ArrayList<>();

    protected Tentativa() {
    }

    public Tentativa(Long estudanteId, TipoAtividade tipo, Long aulaId, Long disciplinaId, List<Long> questoes) {
        if (questoes == null || questoes.isEmpty()) {
            throw new IllegalArgumentException("Não há questões disponíveis para esta atividade.");
        }
        this.estudanteId = Objects.requireNonNull(estudanteId);
        this.tipo = Objects.requireNonNull(tipo);
        this.aulaId = aulaId;
        this.disciplinaId = disciplinaId;
        this.questoes.addAll(questoes);
        this.iniciadaEm = Instant.now();
    }

    public boolean apresentou(Long questaoId) {
        return questoes.contains(questaoId);
    }

    /** Fecha a tentativa: questões não verificadas contam como erradas (D6). Só uma vez. */
    public void finalizar(List<RespostaTentativa> respostas) {
        if (finalizadaEm != null) {
            throw new IllegalStateException("A tentativa já foi finalizada.");
        }
        total = questoes.size();
        acertos = (int) respostas.stream().filter(RespostaTentativa::isCorreta).count();
        nota = respostas.stream().map(RespostaTentativa::getNota).reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        finalizadaEm = Instant.now();
    }

    public boolean isFinalizada() {
        return finalizadaEm != null;
    }

    public Long getId() {
        return id;
    }

    public Long getEstudanteId() {
        return estudanteId;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public Long getAulaId() {
        return aulaId;
    }

    public Long getDisciplinaId() {
        return disciplinaId;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }

    public Instant getFinalizadaEm() {
        return finalizadaEm;
    }

    public Integer getAcertos() {
        return acertos;
    }

    public Integer getTotal() {
        return total;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public List<Long> getQuestoes() {
        return List.copyOf(questoes);
    }
}
