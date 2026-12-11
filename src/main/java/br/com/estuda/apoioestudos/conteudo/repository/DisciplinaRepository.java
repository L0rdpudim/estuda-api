package br.com.estuda.apoioestudos.conteudo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    List<Disciplina> findByAnoEscolarIdOrderByOrdemAsc(Long anoEscolarId);
}
