package br.com.estuda.apoioestudos.atividade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.atividade.entity.Questao;

public interface QuestaoRepository extends JpaRepository<Questao, Long> {

    /** Questões fixas de uma aula, na ordem de exibição (RN-022). */
    List<Questao> findByAulaIdOrderByOrdemAsc(Long aulaId);
}
