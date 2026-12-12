package br.com.estuda.apoioestudos.personalizacao.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasResponse;
import br.com.estuda.apoioestudos.personalizacao.entity.PreferenciaEstudo;

public interface PreferenciaEstudoRepository extends JpaRepository<PreferenciaEstudo, Long> {

    /**
     * Fila por estudante até o fim da transação: duas abas gravando juntas não disputam a chave nem as
     * listas. Trava consultiva do PostgreSQL (não trava tabela nem exige permissão); a chave é o id.
     */
    @Query(value = "select 1 from (select pg_advisory_xact_lock(:usuarioId)) as trava", nativeQuery = true)
    int travarDoEstudante(Long usuarioId);

    /** Ano escolar com a etapa, para validar e mostrar a escolaridade. */
    @Query("""
        select new br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasResponse$Ano(a.id, a.nome, e.id, e.nome)
        from AnoEscolar a join a.etapaEnsino e where a.id = :anoId""")
    Optional<PreferenciasResponse.Ano> ano(Long anoId);

    /** Disciplinas dentre {@code ids} que pertencem ao ano, na ordem do catálogo. */
    @Query("""
        select new br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasResponse$Disciplina(d.id, d.nome)
        from Disciplina d where d.id in :ids and d.anoEscolar.id = :anoId order by d.ordem""")
    List<PreferenciasResponse.Disciplina> disciplinasDoAno(Collection<Long> ids, Long anoId);
}
