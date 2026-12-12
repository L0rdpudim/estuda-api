package br.com.estuda.apoioestudos.atividade.entity;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import br.com.estuda.apoioestudos.atividade.formato.DefinicaoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.FormatoQuestao;
import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;
import br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao;

/**
 * Questão de aula, prática ou ENEM (#009, RN-022 a RN-028). O gabarito fica numa coluna
 * separada e não tem getter: só a correção no backend o acessa, por {@link #definicao()}.
 */
@Entity
@Table(name = "tb_questao")
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "formato", nullable = false, length = 30)
    private FormatoQuestao formato;

    @Enumerated(EnumType.STRING)
    @Column(name = "uso", nullable = false, length = 20)
    private UsoQuestao uso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aula_id")
    private Aula aula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prova_enem_id")
    private ProvaEnem provaEnem;

    @Column(name = "ordem")
    private Integer ordem;

    @Column(name = "enunciado", nullable = false, columnDefinition = "TEXT")
    private String enunciado;

    @Column(name = "explicacao", columnDefinition = "TEXT")
    private String explicacao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "estrutura", nullable = false)
    private String estrutura;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gabarito", nullable = false)
    private String gabarito;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoPublicacao situacao = SituacaoPublicacao.RASCUNHO;

    @Column(name = "publicada_em")
    private Instant publicadaEm;

    @Transient
    private DefinicaoQuestao definicao;

    protected Questao() {}

    private Questao(UsoQuestao uso, Disciplina disciplina, String enunciado, String explicacao,
        DefinicaoQuestao definicao) {
        if (enunciado == null || enunciado.isBlank()) {
            throw new IllegalArgumentException("O enunciado é obrigatório.");
        }
        this.uso = uso;
        this.disciplina = Objects.requireNonNull(disciplina, "A disciplina é obrigatória.");
        this.definicao = Objects.requireNonNull(definicao, "O conteúdo da questão é obrigatório.");
        this.formato = definicao.formato();
        this.enunciado = enunciado.trim();
        this.explicacao = explicacao == null || explicacao.isBlank() ? null : explicacao.trim();
        this.estrutura = DefinicaoJson.estrutura(definicao);
        this.gabarito = DefinicaoJson.gabarito(definicao);
    }

    /** Questão fixa da aula, na posição {@code ordem}: múltipla escolha ou verdadeiro ou falso (RN-022). */
    public static Questao deAula(Aula aula, int ordem, String enunciado, String explicacao,
        DefinicaoQuestao definicao) {
        if (!definicao.formato().permitidoEmAula()) {
            throw new IllegalArgumentException(
                "Questões de aula são de múltipla escolha ou verdadeiro ou falso.");
        }
        if (ordem < 1) {
            throw new IllegalArgumentException("A ordem deve ser maior que zero.");
        }
        Questao questao = new Questao(UsoQuestao.AULA, aula.getDisciplina(), enunciado, explicacao, definicao);
        questao.aula = aula;
        questao.ordem = ordem;
        return questao;
    }

    /** Questão do banco sorteável da prática (RN-022). */
    public static Questao dePratica(Disciplina disciplina, String enunciado, String explicacao,
        DefinicaoQuestao definicao) {
        return new Questao(UsoQuestao.PRATICA, disciplina, enunciado, explicacao, definicao);
    }

    /** Questão do ENEM: sempre com prova/ano, número na prova e disciplina (RN-023, RN-029). */
    public static Questao doEnem(ProvaEnem prova, int numero, Disciplina disciplina, String enunciado,
        String explicacao, DefinicaoQuestao definicao) {
        if (numero < 1) {
            throw new IllegalArgumentException("O número da questão na prova deve ser maior que zero.");
        }
        Questao questao = new Questao(UsoQuestao.ENEM, disciplina, enunciado, explicacao, definicao);
        questao.provaEnem = Objects.requireNonNull(prova, "A prova do ENEM é obrigatória.");
        questao.ordem = numero;
        return questao;
    }

    /** Idempotente: republicar não altera a data da primeira publicação. */
    public void publicar() {
        if (situacao != SituacaoPublicacao.PUBLICADO) {
            situacao = SituacaoPublicacao.PUBLICADO;
            publicadaEm = Instant.now();
        }
    }

    /** Definição completa, com gabarito: uso exclusivo da correção no backend (RN-026). */
    public DefinicaoQuestao definicao() {
        if (definicao == null) {
            definicao = DefinicaoJson.ler(formato, estrutura, gabarito);
        }
        return definicao;
    }

    public Long getId() { return id; }
    public FormatoQuestao getFormato() { return formato; }
    public UsoQuestao getUso() { return uso; }
    public Disciplina getDisciplina() { return disciplina; }
    public Aula getAula() { return aula; }
    public ProvaEnem getProvaEnem() { return provaEnem; }
    public Integer getOrdem() { return ordem; }
    public String getEnunciado() { return enunciado; }

    /** Exibida só depois da verificação (D7). */
    public String getExplicacao() { return explicacao; }

    /** JSON do que o estudante vê; nunca contém o gabarito. */
    public String getEstrutura() { return estrutura; }
    public SituacaoPublicacao getSituacao() { return situacao; }
    public Instant getPublicadaEm() { return publicadaEm; }
}
