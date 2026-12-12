package br.com.estuda.apoioestudos.validacao.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import jakarta.persistence.LockModeType;

public interface SolicitacaoValidacaoRepository extends JpaRepository<SolicitacaoValidacao, Long> {

    List<SolicitacaoValidacao> findByProfessorIdOrderByIdDesc(Long professorId);

    boolean existsByProfessorIdAndSituacao(Long professorId, SituacaoSolicitacao situacao);

    /** Trava a linha: dois analistas (ou o professor cancelando) não decidem a mesma solicitação juntos. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitacaoValidacao s where s.id = :id")
    Optional<SolicitacaoValidacao> travar(Long id);

    /** Fila da equipe: as mais antigas primeiro. */
    List<SolicitacaoValidacao> findBySituacaoOrderByEnviadaEmAsc(SituacaoSolicitacao situacao, Limit limite);

    /** Decididas antes do limite e com documentos ainda guardados (R5). */
    @Query("""
        select s from SolicitacaoValidacao s
        where s.situacao in (br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao.APROVADA,
                             br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao.RECUSADA)
          and s.analisadaEm < :limite and s.documentosExcluidosEm is null
        """)
    List<SolicitacaoValidacao> comRetencaoVencida(Instant limite);
}
