package br.com.estuda.apoioestudos.atividade.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.atividade.entity.ProvaEnem;

public interface ProvaEnemRepository extends JpaRepository<ProvaEnem, Long> {
}
