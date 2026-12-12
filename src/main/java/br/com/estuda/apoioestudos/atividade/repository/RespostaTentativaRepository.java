package br.com.estuda.apoioestudos.atividade.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import br.com.estuda.apoioestudos.atividade.entity.RespostaTentativa;

/** Só inclusão e consulta: respostas verificadas não mudam (RN-034). */
public interface RespostaTentativaRepository extends Repository<RespostaTentativa, Long> {

    RespostaTentativa save(RespostaTentativa resposta);

    boolean existsByTentativaIdAndQuestaoId(Long tentativaId, Long questaoId);

    List<RespostaTentativa> findByTentativaIdOrderByIdAsc(Long tentativaId);
}
