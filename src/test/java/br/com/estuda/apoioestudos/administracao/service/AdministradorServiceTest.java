package br.com.estuda.apoioestudos.administracao.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.usuario.dto.LoginRequest;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.service.CredenciaisInvalidasException;
import br.com.estuda.apoioestudos.usuario.service.EmailJaCadastradoException;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdministradorServiceTest {

    private static final String SENHA = "senha-administrativa-forte";

    @Autowired private AdministradorService administradorService;
    @Autowired private RegistroAuditoriaRepository auditoria;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UsuarioService usuarioService;
    @Autowired private JwtService jwtService;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private MockMvc mvc;
    @Autowired private br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository usuarios;

    @Test
    @DisplayName("Cria conta nominal de administração e registra na auditoria (CT-037, CT-038)")
    void criaContaComAuditoria() {
        var conta = administradorService.criar("Equipe Um", " Admin@Estuda.dev ", SENHA, "teste");

        assertThat(conta.getEmail()).isEqualTo("admin@estuda.dev");
        assertThat(conta.getPerfil().getTipo()).isEqualTo(TipoPerfil.ADMINISTRACAO);
        assertThat(conta.getPerfil().getStatusValidacaoProfessor()).isNull();
        assertThat(passwordEncoder.matches(SENHA, conta.getSenhaHash())).isTrue();

        var registros = auditoria.findByAlvoIdOrderByIdAsc(conta.getId());
        assertThat(registros).singleElement().satisfies(r -> {
            assertThat(r.getAcao()).isEqualTo(AcaoAdministrativa.CONTA_ADMINISTRATIVA_CRIADA);
            assertThat(r.getResponsavelId()).isNull();
            assertThat(r.getDetalhe()).contains("script interno", "teste");
            assertThat(r.getRegistradoEm()).isNotNull();
        });
    }

    @Test
    @DisplayName("Recusa senha fraca, e-mail inválido e e-mail já cadastrado")
    void recusaDadosInvalidos() {
        assertThatThrownBy(() -> administradorService.criar("Equipe", "a@estuda.dev", "curta-123", "t"))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("12 caracteres");
        assertThatThrownBy(() -> administradorService.criar("Equipe", "sem-arroba", SENHA, "t"))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("e-mail");

        administradorService.criar("Equipe", "repetido@estuda.dev", SENHA, "t");
        assertThatThrownBy(() -> administradorService.criar("Outra", "REPETIDO@estuda.dev", SENHA, "t"))
            .isInstanceOf(EmailJaCadastradoException.class);
    }

    @Test
    @DisplayName("Conta de administração não entra pela API pública: login e token recusados (RN-036)")
    void administracaoNaoUsaApiPublica() throws Exception {
        var conta = administradorService.criar("Equipe", "oculto@estuda.dev", SENHA, "t");

        // Mesma resposta de credencial errada: o login não revela que a conta existe.
        assertThatThrownBy(() -> usuarioService.autenticar(new LoginRequest("oculto@estuda.dev", SENHA)))
            .isInstanceOf(CredenciaisInvalidasException.class);

        mvc.perform(get("/api/v1/auth/me")
                .header("Authorization", "Bearer " + jwtService.gerarToken(conta)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Na instância pública, /admin/** responde igual a uma rota inexistente (CT-035)")
    void rotasAdministrativasNaoExistemNaInstanciaPublica() throws Exception {
        var estudante = usuarios.saveAndFlush(new br.com.estuda.apoioestudos.usuario.entity.Usuario(
            "Bia", "bia@estuda.dev", passwordEncoder.encode("senha-segura-123"), TipoPerfil.ESTUDANTE));
        String token = "Bearer " + jwtService.gerarToken(estudante);

        for (String rota : new String[] {"/admin/api/v1/auditoria", "/rota-que-nao-existe"}) {
            mvc.perform(get(rota)).andExpect(status().isUnauthorized());
            mvc.perform(get(rota).header("Authorization", token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Recurso não encontrado."));
        }
        mvc.perform(post("/admin/api/v1/auth/login").header("Authorization", token))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Auditoria é imutável: o banco recusa UPDATE, DELETE e TRUNCATE")
    void auditoriaImutavel() {
        var conta = administradorService.criar("Equipe", "imutavel@estuda.dev", SENHA, "t");
        Long registro = auditoria.findByAlvoIdOrderByIdAsc(conta.getId()).getFirst().getId();

        for (String comando : List.of(
            "UPDATE tb_auditoria_administrativa SET detalhe = 'adulterado' WHERE id = " + registro,
            "DELETE FROM tb_auditoria_administrativa WHERE id = " + registro,
            "TRUNCATE tb_auditoria_administrativa")) {
            // Ponto de salvamento: no PostgreSQL, um erro invalida o resto da transação do teste.
            jdbc.execute("SAVEPOINT antes");
            assertThatThrownBy(() -> jdbc.execute(comando))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("não pode ser alterada");
            jdbc.execute("ROLLBACK TO SAVEPOINT antes");
        }
    }
}
