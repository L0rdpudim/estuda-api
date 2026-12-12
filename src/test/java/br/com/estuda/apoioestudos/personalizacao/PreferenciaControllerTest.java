package br.com.estuda.apoioestudos.personalizacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;

/** Questionário de personalização (#017, RN-017 a RN-019, DT-012). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PreferenciaControllerTest {

    private static final String URL = "/api/v1/preferencias";

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate banco;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;

    private String estudante;
    private long terceiro;
    private long fisica;
    private long matematica;
    private long portuguesDoPrimeiro;

    @BeforeEach
    void preparar() {
        long medio = id("INSERT INTO tb_etapa_ensino (nome, ordem) VALUES ('Médio', 1) RETURNING id");
        long fundamental = id("INSERT INTO tb_etapa_ensino (nome, ordem) VALUES ('Fundamental', 2) RETURNING id");
        terceiro = id("INSERT INTO tb_ano_escolar (etapa_ensino_id, nome, ordem) VALUES (?, '3º ano', 3) RETURNING id", medio);
        long primeiro = id("INSERT INTO tb_ano_escolar (etapa_ensino_id, nome, ordem) VALUES (?, '1º ano', 1) RETURNING id", fundamental);
        matematica = id("INSERT INTO tb_disciplina (ano_escolar_id, nome, ordem) VALUES (?, 'Matemática', 1) RETURNING id", terceiro);
        fisica = id("INSERT INTO tb_disciplina (ano_escolar_id, nome, ordem) VALUES (?, 'Física', 2) RETURNING id", terceiro);
        portuguesDoPrimeiro = id("INSERT INTO tb_disciplina (ano_escolar_id, nome, ordem) VALUES (?, 'Português', 1) RETURNING id", primeiro);
        estudante = token("Ana", "ana@estuda.dev", TipoPerfil.ESTUDANTE);
    }

    @Test
    @DisplayName("Sem resposta, o questionário está pendente; responder salva e atualizar substitui tudo (RN-017, RN-019)")
    void responderEAtualizar() throws Exception {
        chamar(get(URL), estudante).andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("PENDENTE"))
            .andExpect(jsonPath("$.disciplinas").isEmpty());

        chamar(put(URL).content("""
                {"anoEscolarId":%d,"disciplinaIds":[%d,%d],"metodologias":["VIDEO","TEXTO"],"interesseEnem":true}
                """.formatted(terceiro, fisica, matematica)), estudante)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("RESPONDIDO"))
            .andExpect(jsonPath("$.anoEscolar.nome").value("3º ano"))
            .andExpect(jsonPath("$.anoEscolar.etapa").value("Médio"))
            .andExpect(jsonPath("$.disciplinas.length()").value(2))
            .andExpect(jsonPath("$.disciplinas[0].nome").value("Matemática"))
            .andExpect(jsonPath("$.disciplinas[1].nome").value("Física"))
            .andExpect(jsonPath("$.metodologias.length()").value(2))
            .andExpect(jsonPath("$.metodologias[0]").value("TEXTO"))
            .andExpect(jsonPath("$.metodologias[1]").value("VIDEO"))
            .andExpect(jsonPath("$.interesseEnem").value(true))
            .andExpect(jsonPath("$.atualizadaEm").isNotEmpty());

        chamar(put(URL).content("""
                {"anoEscolarId":%d,"disciplinaIds":[%d],"metodologias":["ATIVIDADES_PRATICAS"],"interesseEnem":false}
                """.formatted(terceiro, fisica)), estudante)
            .andExpect(status().isOk());
        chamar(get(URL), estudante)
            .andExpect(jsonPath("$.disciplinas.length()").value(1))
            .andExpect(jsonPath("$.disciplinas[0].nome").value("Física"))
            .andExpect(jsonPath("$.metodologias.length()").value(1))
            .andExpect(jsonPath("$.metodologias[0]").value("ATIVIDADES_PRATICAS"))
            .andExpect(jsonPath("$.interesseEnem").value(false));
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_preferencia_disciplina", Long.class)).isEqualTo(1);

        // Só o interesse no ENEM é obrigatório: o resto pode ficar em branco.
        chamar(put(URL).content("{\"interesseEnem\":true}"), estudante)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.anoEscolar").doesNotExist())
            .andExpect(jsonPath("$.disciplinas").isEmpty());
    }

    @Test
    @DisplayName("Ignorar não guarda respostas, pode repetir e depois responder; após responder, ignorar é 409 (RN-018)")
    void ignorar() throws Exception {
        chamar(post(URL + "/ignorar"), estudante).andExpect(status().isNoContent());
        chamar(post(URL + "/ignorar"), estudante).andExpect(status().isNoContent());
        chamar(get(URL), estudante).andExpect(jsonPath("$.situacao").value("IGNORADO"));

        chamar(put(URL).content("{\"anoEscolarId\":%d,\"interesseEnem\":true}".formatted(terceiro)), estudante)
            .andExpect(jsonPath("$.situacao").value("RESPONDIDO"));
        chamar(post(URL + "/ignorar"), estudante)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("Você já respondeu o questionário; atualize suas preferências quando quiser."));
        chamar(get(URL), estudante).andExpect(jsonPath("$.situacao").value("RESPONDIDO"));
    }

    @Test
    @DisplayName("Respostas inválidas são recusadas com a mensagem e nada é gravado")
    void validacoes() throws Exception {
        record Caso(String corpo, String mensagem) { }
        var casos = List.of(
            new Caso("{\"anoEscolarId\":%d,\"disciplinaIds\":[%d],\"interesseEnem\":true}".formatted(terceiro, portuguesDoPrimeiro),
                "As disciplinas de interesse devem ser do ano escolar escolhido."),
            new Caso("{\"disciplinaIds\":[%d],\"interesseEnem\":true}".formatted(fisica),
                "Escolha o ano escolar para indicar disciplinas de interesse."),
            new Caso("{\"anoEscolarId\":999999,\"interesseEnem\":true}", "Ano escolar não encontrado."),
            new Caso("{\"anoEscolarId\":%d}".formatted(terceiro), null),
            new Caso("{\"metodologias\":[\"PODCAST\"],\"interesseEnem\":true}", null));
        for (Caso caso : casos) {
            var resultado = chamar(put(URL).content(caso.corpo()), estudante).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
            if (caso.mensagem() != null) {
                resultado.andExpect(jsonPath("$.mensagem").value(caso.mensagem()));
            }
        }
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_preferencia_estudo", Long.class)).isZero();
    }

    @Test
    @DisplayName("Visitante recebe 401 e professor 403: nada é gravado para professores (RN-039)")
    void permissoes() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        mvc.perform(post(URL + "/ignorar")).andExpect(status().isUnauthorized());
        String professor = token("Prof", "prof@estuda.dev", TipoPerfil.PROFESSOR);
        chamar(get(URL), professor).andExpect(status().isForbidden());
        chamar(put(URL).content("{\"interesseEnem\":true}"), professor).andExpect(status().isForbidden());
        chamar(post(URL + "/ignorar"), professor).andExpect(status().isForbidden());
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_preferencia_estudo", Long.class)).isZero();
    }

    @Test
    @DisplayName("O banco recusa questionário ignorado com respostas")
    void bancoRecusaIgnoradoComRespostas() {
        long usuario = usuarios.buscarPorEmail("ana@estuda.dev").orElseThrow().getId();
        banco.execute("SAVEPOINT antes");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> banco.update(
                "INSERT INTO tb_preferencia_estudo (usuario_id, situacao, interesse_enem, atualizada_em) VALUES (?, 'IGNORADO', true, now())",
                usuario))
            .hasMessageContaining("ck_tb_preferencia_estudo_respostas");
        banco.execute("ROLLBACK TO SAVEPOINT antes");
    }

    private ResultActions chamar(MockHttpServletRequestBuilder pedido, String token) throws Exception {
        return mvc.perform(pedido.header("Authorization", token).contentType(MediaType.APPLICATION_JSON));
    }

    private String token(String nome, String email, TipoPerfil perfil) {
        return "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(new Usuario(nome, email, "hash", perfil)));
    }

    private long id(String sql, Object... parametros) {
        return banco.queryForObject(sql, Long.class, parametros);
    }
}
