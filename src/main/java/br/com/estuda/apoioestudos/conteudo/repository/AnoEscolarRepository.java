package br.com.estuda.apoioestudos.conteudo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.estuda.apoioestudos.conteudo.entity.AnoEscolar;

public interface AnoEscolarRepository extends JpaRepository<AnoEscolar, Long> {

    List<AnoEscolar> findByEtapaEnsinoIdOrderByOrdemAsc(Long etapaEnsinoId);
}
