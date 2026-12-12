package br.com.estuda.apoioestudos.atividade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.atividade.dto.DisciplinaEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.ProvaEnemResponse;
import br.com.estuda.apoioestudos.atividade.entity.ProvaEnem;
import br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao;

public interface ProvaEnemRepository extends JpaRepository<ProvaEnem, Long> {

    /** Provas com questões publicadas, da mais recente para a mais antiga (RN-029). */
    @Query("""
        select new br.com.estuda.apoioestudos.atividade.dto.ProvaEnemResponse(p.id, p.ano, p.nome, count(q))
        from Questao q join q.provaEnem p
        where q.situacao = :publicado
        group by p.id, p.ano, p.nome
        order by p.ano desc, p.nome
        """)
    List<ProvaEnemResponse> comQuestoes(SituacaoPublicacao publicado);

    /** Disciplinas com questões publicadas do ENEM, para o filtro por disciplina (RN-030). */
    @Query("""
        select new br.com.estuda.apoioestudos.atividade.dto.DisciplinaEnemResponse(d.id, d.nome, count(q))
        from Questao q join q.disciplina d
        where q.uso = br.com.estuda.apoioestudos.atividade.entity.UsoQuestao.ENEM and q.situacao = :publicado
        group by d.id, d.nome
        order by d.nome
        """)
    List<DisciplinaEnemResponse> disciplinasComQuestoes(SituacaoPublicacao publicado);
}
