package br.com.estuda.apoioestudos.conteudo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;

public interface EtapaEnsinoRepository extends JpaRepository<EtapaEnsino, Long> {

    List<EtapaEnsino> findAllByOrderByOrdemAsc();
}
