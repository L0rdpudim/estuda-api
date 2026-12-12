package br.com.estuda.apoioestudos.atividade.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import br.com.estuda.apoioestudos.atividade.entity.Tentativa;

public interface TentativaRepository extends JpaRepository<Tentativa, Long> {

    /** Só a do próprio estudante; trava a linha para a verificação e a finalização não se cruzarem. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tentativa> findByIdAndEstudanteId(Long id, Long estudanteId);
}
