package br.com.estuda.apoioestudos.conteudo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    List<Aula> findByDisciplinaIdAndSituacaoOrderByOrdemAsc(
        Long disciplinaId,
        SituacaoPublicacao situacao
    );

    @EntityGraph(attributePaths = "materiais")
    Optional<Aula> findWithMateriaisByIdAndSituacao(Long id, SituacaoPublicacao situacao);

    boolean existsByIdAndSituacao(Long id, SituacaoPublicacao situacao);
}
