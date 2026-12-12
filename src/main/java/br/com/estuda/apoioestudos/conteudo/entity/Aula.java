package br.com.estuda.apoioestudos.conteudo.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_aula")
public class Aula extends EntidadeCatalogo {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    /** Identificador estável usado pelo site para a apresentação da aula (V13); opcional. */
    @Column(name = "chave", length = 60)
    private String chave;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoPublicacao situacao = SituacaoPublicacao.RASCUNHO;

    @Column(name = "publicada_em")
    private Instant publicadaEm;

    @OneToMany(mappedBy = "aula", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<MaterialDidatico> materiais = new ArrayList<>();

    protected Aula() {}

    Aula(String titulo, String descricao, int ordem) {
        this.titulo = textoObrigatorio(titulo, "O título da aula é obrigatório.");
        this.descricao = textoOpcional(descricao);
        this.ordem = validarOrdem(ordem);
    }

    void associarDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public void definirChave(String chave) {
        if (chave != null && !chave.matches("[a-z0-9]+(-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("A chave da aula usa só letras minúsculas, números e hífens.");
        }
        this.chave = chave;
    }

    /** Idempotente: republicar não altera a data da primeira publicação. */
    public void publicar() {
        if (situacao != SituacaoPublicacao.PUBLICADO) {
            situacao = SituacaoPublicacao.PUBLICADO;
            publicadaEm = Instant.now();
        }
    }

    public MaterialDidatico adicionarMaterialTexto(String titulo, String conteudo, int ordem) {
        return adicionarMaterial(
            new MaterialDidatico(TipoMaterialDidatico.TEXTO, titulo, conteudo, null, ordem)
        );
    }

    public MaterialDidatico adicionarMaterialVideo(String titulo, String url, int ordem) {
        return adicionarMaterial(new MaterialDidatico(TipoMaterialDidatico.VIDEO, titulo, null, url, ordem));
    }

    public MaterialDidatico adicionarReferencia(String titulo, String citacao, String url, int ordem) {
        return adicionarMaterial(
            new MaterialDidatico(TipoMaterialDidatico.REFERENCIA, titulo, citacao, url, ordem)
        );
    }

    private MaterialDidatico adicionarMaterial(MaterialDidatico material) {
        material.associarAula(this);
        materiais.add(material);
        return material;
    }

    public Disciplina getDisciplina() { return disciplina; }
    public String getTitulo() { return titulo; }
    public String getChave() { return chave; }
    public String getDescricao() { return descricao; }
    public int getOrdem() { return ordem; }
    public SituacaoPublicacao getSituacao() { return situacao; }
    public Instant getPublicadaEm() { return publicadaEm; }
    public List<MaterialDidatico> getMateriais() { return List.copyOf(materiais); }
}
