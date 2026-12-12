package br.com.estuda.apoioestudos.config;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.estuda.apoioestudos.common.ApiExceptionHandler;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Autentica o Bearer token e carrega o usuário do banco (uma consulta pela chave primária,
 * com o perfil), de modo que desativação e mudanças de perfil valem na requisição seguinte.
 * A regra de permissões define a instância: {@link #publico} aceita estudantes e professores;
 * {@link #administrativo}, só a equipe de administração. Sem permissão, a resposta é 401.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final List<SimpleGrantedAuthority> PERMISSOES_ESTUDANTE =
        List.of(new SimpleGrantedAuthority("ROLE_ESTUDANTE"));
    private static final List<SimpleGrantedAuthority> PERMISSOES_PROFESSOR = List.of(
        new SimpleGrantedAuthority("ROLE_ESTUDANTE"),
        new SimpleGrantedAuthority("ROLE_PROFESSOR"));
    private static final List<SimpleGrantedAuthority> PERMISSOES_ADMIN =
        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final Function<Usuario, List<SimpleGrantedAuthority>> permissoes;

    private JwtAuthenticationFilter(
        JwtService jwtService,
        UsuarioRepository usuarioRepository,
        Function<Usuario, List<SimpleGrantedAuthority>> permissoes
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.permissoes = permissoes;
    }

    /** API pública: contas ativas de estudante e professor (permissão docente só se validado). */
    public static JwtAuthenticationFilter publico(JwtService jwt, UsuarioRepository repositorio) {
        return new JwtAuthenticationFilter(jwt, repositorio, usuario -> {
            if (!usuario.podeUsarApiPublica()) {
                return List.of();
            }
            var perfil = usuario.getPerfil();
            return perfil.getTipo() == TipoPerfil.PROFESSOR
                && perfil.getStatusValidacaoProfessor() == StatusValidacaoProfessor.VALIDADO
                ? PERMISSOES_PROFESSOR
                : PERMISSOES_ESTUDANTE;
        });
    }

    /** Instância administrativa: só contas ativas de administração. */
    public static JwtAuthenticationFilter administrativo(JwtService jwt, UsuarioRepository repositorio) {
        return new JwtAuthenticationFilter(jwt, repositorio, usuario ->
            usuario.isAtivo() && usuario.getPerfil().getTipo() == TipoPerfil.ADMINISTRACAO
                ? PERMISSOES_ADMIN
                : List.of());
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        Usuario usuario;
        try {
            Long id = jwtService.validarToken(header.substring(7));
            usuario = usuarioRepository.findComPerfilById(id).orElse(null);
        } catch (JwtException | IllegalArgumentException exception) {
            usuario = null;
        }
        var concedidas = usuario == null ? List.<SimpleGrantedAuthority>of() : permissoes.apply(usuario);
        if (concedidas.isEmpty()) {
            SecurityContextHolder.clearContext();
            ApiExceptionHandler.escrever(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Token inválido ou expirado.");
            return;
        }

        var perfil = usuario.getPerfil();
        var principal = new UsuarioAutenticado(
            usuario.getId(), usuario.getEmail(), perfil.getTipo(), perfil.getStatusValidacaoProfessor());
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, concedidas));

        filterChain.doFilter(request, response);
    }
}
