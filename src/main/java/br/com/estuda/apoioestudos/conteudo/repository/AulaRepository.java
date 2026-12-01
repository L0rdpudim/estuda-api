package br.com.estuda.apoioestudos.conteudo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.conteudo.entity.Aula;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    List<Aula> findByDisciplinaIdOrderByOrdemAsc(Long disciplinaId);
}
