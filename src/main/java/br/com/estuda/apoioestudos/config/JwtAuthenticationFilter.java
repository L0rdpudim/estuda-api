package br.com.estuda.apoioestudos.config;

import java.io.IOException;
import java.util.List;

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
 * com o perfil). Conta desativada, inexistente ou de administração é recusada, e mudanças
 * de perfil ou de validação do professor valem na requisição seguinte, sem esperar o token
 * expirar.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final List<SimpleGrantedAuthority> PERMISSOES_ESTUDANTE =
        List.of(new SimpleGrantedAuthority("ROLE_ESTUDANTE"));
    private static final List<SimpleGrantedAuthority> PERMISSOES_PROFESSOR = List.of(
        new SimpleGrantedAuthority("ROLE_ESTUDANTE"),
        new SimpleGrantedAuthority("ROLE_PROFESSOR"));

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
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
            usuario = usuarioRepository.findComPerfilById(id)
                .filter(Usuario::podeUsarApiPublica)
                .orElse(null);
        } catch (JwtException | IllegalArgumentException exception) {
            usuario = null;
        }
        if (usuario == null) {
            SecurityContextHolder.clearContext();
            ApiExceptionHandler.escrever(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Token inválido ou expirado.");
            return;
        }

        var perfil = usuario.getPerfil();
        var principal = new UsuarioAutenticado(
            usuario.getId(), usuario.getEmail(), perfil.getTipo(), perfil.getStatusValidacaoProfessor());
        var permissoes = perfil.getTipo() == TipoPerfil.PROFESSOR
            && perfil.getStatusValidacaoProfessor() == StatusValidacaoProfessor.VALIDADO
            ? PERMISSOES_PROFESSOR
            : PERMISSOES_ESTUDANTE;
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, permissoes));

        filterChain.doFilter(request, response);
    }
}
