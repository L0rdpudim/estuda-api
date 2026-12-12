package br.com.estuda.apoioestudos.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import io.jsonwebtoken.JwtException;

class JwtAuthenticationFilterTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final JwtAuthenticationFilter filter = JwtAuthenticationFilter.publico(jwtService, repository);

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Professor pendente autentica como estudante; validado recebe permissão docente")
    void permissoesVemDoStatusAtualNoBanco() throws Exception {
        Usuario professor = usuario(TipoPerfil.PROFESSOR);
        when(jwtService.validarToken("t")).thenReturn(10L);
        when(repository.findComPerfilById(10L)).thenReturn(Optional.of(professor));

        assertThat(autenticar("t").getStatus()).isEqualTo(200);
        assertThat(permissoes()).containsExactly("ROLE_ESTUDANTE");

        professor.getPerfil().atualizarStatusValidacaoProfessor(StatusValidacaoProfessor.VALIDADO);
        autenticar("t");
        assertThat(permissoes()).containsExactly("ROLE_ESTUDANTE", "ROLE_PROFESSOR");
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
            .hasFieldOrPropertyWithValue("id", 10L);
    }

    @Test
    @DisplayName("Token inválido, conta inativa, removida ou de administração interrompem com 401 em JSON")
    void recusaTokenInvalidoContaInativaOuInexistente() throws Exception {
        when(jwtService.validarToken("invalido")).thenThrow(new JwtException("inválido"));
        Usuario inativo = usuario(TipoPerfil.ESTUDANTE);
        ReflectionTestUtils.setField(inativo, "ativo", false);
        when(jwtService.validarToken("inativo")).thenReturn(10L);
        when(repository.findComPerfilById(10L)).thenReturn(Optional.of(inativo));
        when(jwtService.validarToken("removido")).thenReturn(99L);
        when(repository.findComPerfilById(99L)).thenReturn(Optional.empty());
        when(jwtService.validarToken("admin")).thenReturn(20L);
        when(repository.findComPerfilById(20L)).thenReturn(Optional.of(usuario(TipoPerfil.ADMINISTRACAO)));

        for (String token : new String[] {"invalido", "inativo", "removido", "admin"}) {
            var chain = new MockFilterChain();
            var response = autenticar(token, chain);
            assertThat(response.getStatus()).isEqualTo(401);
            assertThat(response.getContentAsString()).contains("\"mensagem\"");
            assertThat(chain.getRequest()).isNull();
        }
    }

    @Test
    @DisplayName("Filtro administrativo aceita só administração (ROLE_ADMIN) e recusa os demais perfis")
    void filtroAdministrativoAceitaSoAdministracao() throws Exception {
        var administrativo = JwtAuthenticationFilter.administrativo(jwtService, repository);
        when(jwtService.validarToken("admin")).thenReturn(20L);
        when(repository.findComPerfilById(20L)).thenReturn(Optional.of(usuario(TipoPerfil.ADMINISTRACAO)));
        when(jwtService.validarToken("estudante")).thenReturn(30L);
        when(repository.findComPerfilById(30L)).thenReturn(Optional.of(usuario(TipoPerfil.ESTUDANTE)));

        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer admin");
        administrativo.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        assertThat(permissoes()).containsExactly("ROLE_ADMIN");

        SecurityContextHolder.clearContext();
        var recusado = new MockHttpServletRequest();
        recusado.addHeader("Authorization", "Bearer estudante");
        var response = new MockHttpServletResponse();
        administrativo.doFilter(recusado, response, new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(401);
    }

    private Usuario usuario(TipoPerfil tipo) {
        var usuario = new Usuario("Ana", "ana@example.com", "$2a$12$hash", tipo);
        ReflectionTestUtils.setField(usuario, "id", 10L);
        return usuario;
    }

    private MockHttpServletResponse autenticar(String token) throws Exception {
        return autenticar(token, new MockFilterChain());
    }

    private MockHttpServletResponse autenticar(String token, MockFilterChain chain) throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    private java.util.List<String> permissoes() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .map(a -> a.getAuthority()).toList();
    }
}
