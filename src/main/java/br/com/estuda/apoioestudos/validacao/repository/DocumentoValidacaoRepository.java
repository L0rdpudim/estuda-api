package br.com.estuda.apoioestudos.validacao.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.validacao.dto.DocumentoValidacaoResponse;
import br.com.estuda.apoioestudos.validacao.entity.DocumentoValidacao;

/**
 * Na instância pública só se usam {@code save}, {@link #contarPorSolicitacao} e {@link #apagarConteudo}:
 * o usuário de banco dela não lê o conteúdo (RN-015).
 */
public interface DocumentoValidacaoRepository extends JpaRepository<DocumentoValidacao, Long> {

    /** Quantidade por solicitação, lendo só id e solicitação. */
    @Query("select d.solicitacaoId, count(d.id) from DocumentoValidacao d where d.solicitacaoId in :solicitacoes group by d.solicitacaoId")
    List<Object[]> contarPorSolicitacao(Collection<Long> solicitacoes);

    /** Metadados sem o conteúdo: a lista da equipe não carrega megabytes de documentos cifrados. */
    @Query("""
        select new br.com.estuda.apoioestudos.validacao.dto.DocumentoValidacaoResponse(d.solicitacaoId, d.id,
            d.tipoConteudo, d.tamanho, d.hashSha256, case when d.conteudoCifrado is null then false else true end)
        from DocumentoValidacao d where d.solicitacaoId in :solicitacoes order by d.id
        """)
    List<DocumentoValidacaoResponse> metadados(Collection<Long> solicitacoes);

    Optional<DocumentoValidacao> findByIdAndSolicitacaoId(Long id, Long solicitacaoId);

    /**
     * Exclusão (R6/R7): conteúdo e chave viram NULL; os metadados ficam para o registro da análise. Grava as
     * alterações pendentes antes e limpa o contexto depois: altere a solicitação antes de chamar. Não filtra
     * pelo conteúdo: o usuário de banco público não pode ler essa coluna nem no WHERE.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update DocumentoValidacao d set d.conteudoCifrado = null, d.chaveCifrada = null where d.solicitacaoId = :solicitacao")
    int apagarConteudo(Long solicitacao);
}
