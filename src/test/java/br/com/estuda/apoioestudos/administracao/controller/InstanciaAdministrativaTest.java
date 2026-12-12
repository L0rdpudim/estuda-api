package br.com.estuda.apoioestudos.administracao.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.administracao.service.AdministradorService;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;

/** Sobe a aplicação com o perfil admin ("test" por último, para usar o banco de testes). */
@SpringBootTest(properties = "app.cors.origens=http://localhost:5500")
@AutoConfigureMockMvc
@ActiveProfiles({"admin", "test"})
@Transactional
class InstanciaAdministrativaTest {

    private static final String SENHA = "senha-administrativa-forte";

    @Autowired private MockMvc mvc;
    @Autowired private AdministradorService administradorService;
    @Autowired private RegistroAuditoriaRepository auditoria;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Equipe entra, consulta a auditoria e o acesso fica registrado com o responsável")
    void loginEAuditoria() throws Exception {
        var conta = administradorService.criar("Equipe", "equipe@estuda.dev", SENHA, "teste");

        String token = token("EQUIPE@estuda.dev", SENHA);

        mvc.perform(get("/admin/api/v1/auditoria").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].acao").value("LOGIN_ADMINISTRATIVO"))
            .andExpect(jsonPath("$[0].responsavelId").value(conta.getId()))
            .andExpect(jsonPath("$[1].acao").value("CONTA_ADMINISTRATIVA_CRIADA"));
        mvc.perform(get("/admin/api/v1/auditoria")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Estudante e senha errada não entram; a tentativa recusada fica na auditoria")
    void loginRecusadoAuditado() throws Exception {
        administradorService.criar("Equipe", "equipe2@estuda.dev", SENHA, "teste");
        usuarios.saveAndFlush(new Usuario("Bia", "bia@estuda.dev",
            passwordEncoder.encode("senha-segura-123"), TipoPerfil.ESTUDANTE));

        login("bia@estuda.dev", "senha-segura-123").andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
        login("equipe2@estuda.dev", "senha-errada-123456").andExpect(status().isUnauthorized());

        assertThat(auditoria.findTop100ByOrderByIdDesc())
            .filteredOn(r -> r.getAcao() == AcaoAdministrativa.LOGIN_ADMINISTRATIVO_RECUSADO)
            .extracting(r -> r.getDetalhe())
            .contains("E-mail informado: bia@estuda.dev", "E-mail informado: equipe2@estuda.dev");
    }

    @Test
    @DisplayName("Rotas públicas não existem na instância administrativa")
    void semRotasPublicas() throws Exception {
        mvc.perform(get("/api/v1/catalogo/etapas")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/status")).andExpect(status().isOk());
        // Sem CORS na administração, mesmo para o endereço do site (#024).
        mvc.perform(get("/api/v1/status").header("Origin", "http://localhost:5500"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                .doesNotExist("Access-Control-Allow-Origin"));
    }

    private String token(String email, String senha) throws Exception {
        String corpo = login(email, senha).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return corpo.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }

    private org.springframework.test.web.servlet.ResultActions login(String email, String senha) throws Exception {
        return mvc.perform(post("/admin/api/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"));
    }
}
