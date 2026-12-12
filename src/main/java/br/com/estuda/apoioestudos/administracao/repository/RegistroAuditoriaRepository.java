package br.com.estuda.apoioestudos.administracao.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;

/** Só inclusão e consulta: a auditoria não oferece alteração nem exclusão. */
public interface RegistroAuditoriaRepository extends Repository<RegistroAuditoria, Long> {

    RegistroAuditoria save(RegistroAuditoria registro);

    List<RegistroAuditoria> findByAlvoIdOrderByIdAsc(Long alvoId);

    List<RegistroAuditoria> findTop100ByOrderByIdDesc();
}
