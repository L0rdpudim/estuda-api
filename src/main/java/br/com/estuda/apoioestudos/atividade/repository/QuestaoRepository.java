package br.com.estuda.apoioestudos.atividade.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao;

public interface QuestaoRepository extends JpaRepository<Questao, Long> {

    /** Questões fixas de uma aula, na ordem de exibição (RN-022). */
    List<Questao> findByAulaIdAndSituacaoOrderByOrdemAsc(Long aulaId, SituacaoPublicacao situacao);

    Optional<Questao> findByIdAndSituacao(Long id, SituacaoPublicacao situacao);

    /** Sorteio sem repetição entre as questões publicadas de prática da disciplina (RN-022). */
    @Query(value = """
        SELECT * FROM tb_questao
        WHERE disciplina_id = :disciplinaId AND uso = 'PRATICA' AND situacao = 'PUBLICADO'
        ORDER BY random() LIMIT :quantidade
        """, nativeQuery = true)
    List<Questao> sortearPratica(Long disciplinaId, int quantidade);

    /** Prova completa do ENEM, ou só uma disciplina dela, na ordem dos números (RN-029, RN-031). */
    @Query("""
        select q from Questao q
        where q.provaEnem.id = :provaId and q.situacao = :publicado
            and (:disciplinaId is null or q.disciplina.id = :disciplinaId)
        order by q.ordem
        """)
    List<Questao> daProvaEnem(Long provaId, Long disciplinaId, SituacaoPublicacao publicado);

    /** Sorteio sem repetição entre as questões publicadas do ENEM da disciplina, de qualquer prova (RN-030). */
    @Query(value = """
        SELECT * FROM tb_questao
        WHERE disciplina_id = :disciplinaId AND uso = 'ENEM' AND situacao = 'PUBLICADO'
        ORDER BY random() LIMIT :quantidade
        """, nativeQuery = true)
    List<Questao> sortearEnem(Long disciplinaId, int quantidade);

    /** Aulas publicadas com questões publicadas, das disciplinas pedidas, na ordem (P2). */
    @Query("""
        select distinct new br.com.estuda.apoioestudos.atividade.repository.AulaComQuestoes(
            a.disciplina.id, a.id, a.titulo, a.ordem)
        from Questao q join q.aula a
        where q.situacao = :publicado and a.situacao = :publicado and a.disciplina.id in :disciplinas
        order by a.ordem
        """)
    List<AulaComQuestoes> aulasComQuestoes(Collection<Long> disciplinas, SituacaoPublicacao publicado);
}
