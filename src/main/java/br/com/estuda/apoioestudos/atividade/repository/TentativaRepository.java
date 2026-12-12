package br.com.estuda.apoioestudos.atividade.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import br.com.estuda.apoioestudos.atividade.dto.TentativaResumoResponse;
import br.com.estuda.apoioestudos.atividade.entity.Tentativa;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

public interface TentativaRepository extends JpaRepository<Tentativa, Long> {

    /** Só a do próprio estudante (RN-003). */
    Optional<Tentativa> findByIdAndEstudanteId(Long id, Long estudanteId);

    /** Como a anterior, mas trava a linha para a verificação e a finalização não se cruzarem. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Tentativa t where t.id = :id and t.estudanteId = :estudanteId")
    Optional<Tentativa> travarDoEstudante(Long id, Long estudanteId);

    /** Histórico do estudante, da mais recente para a mais antiga, com os nomes da aula, da disciplina e da prova. */
    @Query(value = """
        select new br.com.estuda.apoioestudos.atividade.dto.TentativaResumoResponse(
            t.id, t.tipo, t.aulaId, a.titulo, t.disciplinaId, d.nome, t.provaEnemId, p.nome,
            t.iniciadaEm, t.finalizadaEm, t.acertos, t.total, t.nota)
        from Tentativa t
            left join Aula a on a.id = t.aulaId
            left join Disciplina d on d.id = t.disciplinaId
            left join ProvaEnem p on p.id = t.provaEnemId
        where t.estudanteId = :estudanteId
            and (:tipo is null or t.tipo = :tipo)
            and (:disciplinaId is null or t.disciplinaId = :disciplinaId)
        order by t.iniciadaEm desc, t.id desc
        """, countQuery = """
        select count(t) from Tentativa t
        where t.estudanteId = :estudanteId
            and (:tipo is null or t.tipo = :tipo)
            and (:disciplinaId is null or t.disciplinaId = :disciplinaId)
        """)
    Page<TentativaResumoResponse> historico(Long estudanteId, TipoAtividade tipo, Long disciplinaId, Pageable pagina);

    /**
     * Tentativas do estudante dos tipos pedidos, com a soma das notas das questões verificadas: base de
     * todos os indicadores (RN-035). Aula e prática formam um bloco e o ENEM, outro (P7).
     */
    @Query("""
        select new br.com.estuda.apoioestudos.atividade.repository.DesempenhoTentativa(
            t.id, t.tipo, t.aulaId, t.disciplinaId, t.provaEnemId, t.iniciadaEm, t.finalizadaEm, t.total, t.nota,
            sum(r.nota))
        from Tentativa t left join RespostaTentativa r on r.tentativaId = t.id
        where t.estudanteId = :estudanteId and t.tipo in :tipos
            and (:disciplinaId is null or t.disciplinaId = :disciplinaId)
        group by t.id, t.tipo, t.aulaId, t.disciplinaId, t.provaEnemId, t.iniciadaEm, t.finalizadaEm, t.total, t.nota
        """)
    List<DesempenhoTentativa> desempenho(Long estudanteId, Long disciplinaId, Collection<TipoAtividade> tipos);

    /** Desempenho por disciplina das questões apresentadas nas tentativas indicadas (ENEM). */
    @Query(value = """
        SELECT q.disciplina_id AS id, d.nome AS nome, count(*) AS questoes, coalesce(sum(r.nota), 0) AS soma
        FROM tb_tentativa_questao tq
            JOIN tb_questao q ON q.id = tq.questao_id
            JOIN tb_disciplina d ON d.id = q.disciplina_id
            LEFT JOIN tb_resposta_tentativa r ON r.tentativa_id = tq.tentativa_id AND r.questao_id = tq.questao_id
        WHERE tq.tentativa_id IN (:tentativas)
        GROUP BY q.disciplina_id, d.nome
        ORDER BY d.nome
        """, nativeQuery = true)
    List<DesempenhoPorDisciplina> porDisciplina(Collection<Long> tentativas);
}
