package br.com.estuda.apoioestudos.usuario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.estuda.apoioestudos.usuario.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Usa lower() para aproveitar o índice único uk_tb_usuario_email_ci (o IgnoreCase
     * do Spring Data gera upper() e varre a tabela) e já traz o perfil na mesma consulta.
     */
    @EntityGraph(attributePaths = "perfil")
    @Query("select u from Usuario u where lower(u.email) = lower(:email)")
    Optional<Usuario> buscarPorEmail(String email);

    /** Usado a cada requisição autenticada: chave primária + perfil em uma consulta. */
    @EntityGraph(attributePaths = "perfil")
    Optional<Usuario> findComPerfilById(Long id);
}
