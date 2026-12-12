package br.com.estuda.apoioestudos.validacao.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Documento comprobatório cifrado (R3). A instância pública só o insere: o usuário de banco dela não
 * lê o conteúdo, então esta entidade só é carregada na instância administrativa. Nunca vai para a API
 * pública nem para logs (RN-015). Apagar é feito por UPDATE em lote (os metadados ficam, R6).
 */
@Entity
@Table(name = "tb_documento_validacao")
public class DocumentoValidacao {

    /**
     * Sequência, e não IDENTITY: com IDENTITY o driver grava com {@code RETURNING *}, que exige ler o
     * conteúdo, e o usuário de banco público não lê (R4).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "documento_validacao")
    @SequenceGenerator(name = "documento_validacao", sequenceName = "sq_tb_documento_validacao", allocationSize = 1)
    private Long id;

    @Column(name = "solicitacao_id", nullable = false, updatable = false)
    private Long solicitacaoId;

    @Column(name = "tipo_conteudo", nullable = false, updatable = false, length = 20)
    private String tipoConteudo;

    @Column(name = "tamanho", nullable = false, updatable = false)
    private int tamanho;

    @Column(name = "hash_sha256", nullable = false, updatable = false, length = 64)
    private String hashSha256;

    @Column(name = "chave_cifrada", updatable = false)
    private byte[] chaveCifrada;

    @Column(name = "conteudo_cifrado", updatable = false)
    private byte[] conteudoCifrado;

    @Column(name = "enviado_em", nullable = false, updatable = false)
    private Instant enviadoEm;

    protected DocumentoValidacao() {}

    public DocumentoValidacao(Long solicitacaoId, String tipoConteudo, int tamanho, String hashSha256,
        byte[] chaveCifrada, byte[] conteudoCifrado) {
        this.solicitacaoId = solicitacaoId;
        this.tipoConteudo = tipoConteudo;
        this.tamanho = tamanho;
        this.hashSha256 = hashSha256;
        this.chaveCifrada = chaveCifrada;
        this.conteudoCifrado = conteudoCifrado;
        this.enviadoEm = Instant.now();
    }

    public boolean isDisponivel() { return conteudoCifrado != null; }

    public Long getId() { return id; }
    public Long getSolicitacaoId() { return solicitacaoId; }
    public String getTipoConteudo() { return tipoConteudo; }
    public int getTamanho() { return tamanho; }
    public String getHashSha256() { return hashSha256; }
    public byte[] getChaveCifrada() { return chaveCifrada; }
    public byte[] getConteudoCifrado() { return conteudoCifrado; }
    public Instant getEnviadoEm() { return enviadoEm; }
}
