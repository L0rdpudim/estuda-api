package br.com.estuda.apoioestudos.conteudo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import tools.jackson.databind.json.JsonMapper;

/**
 * Conteúdo inicial do site (#024, db/conteudo): roda duas vezes sem duplicar e cada questão carregada é
 * corrigida pela API como certa quando respondida com o gabarito do modelo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ConteudoInicialTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate banco;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;
    private final JsonMapper json = JsonMapper.builder().build();
    private String estudante;

    @BeforeEach
    void carregar() {
        var script = new ResourceDatabasePopulator(new ClassPathResource("db/conteudo/R__conteudo_inicial.sql"));
        script.execute(banco.getDataSource());
        script.execute(banco.getDataSource());
        estudante = "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(
            new Usuario("Ana", "ana@estuda.dev", "hash", TipoPerfil.ESTUDANTE)));
    }

    @Test
    @DisplayName("Catálogo do modelo, sem duplicar ao rodar de novo; aulas com chave e referências http(s)")
    void catalogo() throws Exception {
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_etapa_ensino", Long.class)).isEqualTo(2);
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_ano_escolar", Long.class)).isEqualTo(12);
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_disciplina", Long.class)).isEqualTo(8);
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_questao", Long.class)).isEqualTo(30);
        assertThat(banco.queryForObject("SELECT count(*) FROM tb_material_didatico WHERE url IS NOT NULL "
            + "AND url !~ '^https?://'", Long.class)).isZero();

        long fisica = banco.queryForObject("SELECT d.id FROM tb_disciplina d JOIN tb_ano_escolar a ON a.id = d.ano_escolar_id "
            + "JOIN tb_etapa_ensino e ON e.id = a.etapa_ensino_id WHERE e.nome = 'Ensino Médio' AND a.nome = '3º ano' "
            + "AND d.nome = 'Física'", Long.class);
        mvc.perform(get("/api/v1/catalogo/disciplinas/" + fisica + "/aulas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].chave").value("refracao-da-luz"))
            .andExpect(jsonPath("$[1].chave").value("lentes"));
        mvc.perform(get("/api/v1/catalogo/aulas/" + aula("refracao-da-luz")))
            .andExpect(jsonPath("$.titulo").value("Refração da Luz"))
            .andExpect(jsonPath("$.materiais[0].tipo").value("REFERENCIA"));
    }

    @Test
    @DisplayName("Toda questão de aula e de prática é corrigida como certa com o gabarito do modelo (RN-026)")
    void gabaritos() throws Exception {
        for (String chave : List.of("refracao-da-luz", "lentes")) {
            String tentativa = iniciar("{\"tipo\":\"AULA\",\"aulaId\":" + aula(chave) + "}");
            assertThat(responderTudo(tentativa)).as(chave).isEqualTo(chave.equals("lentes") ? 10 : 11);
        }
        long fisica = banco.queryForObject("SELECT disciplina_id FROM tb_aula WHERE chave = 'lentes'", Long.class);
        String pratica = iniciar("{\"tipo\":\"PRATICA\",\"disciplinaId\":" + fisica + ",\"quantidade\":9}");
        assertThat(responderTudo(pratica)).isEqualTo(9);
    }

    /** Responde cada questão com o gabarito gravado e devolve quantas a API corrigiu como certas. */
    private int responderTudo(String tentativa) throws Exception {
        Number id = JsonPath.read(tentativa, "$.id");
        List<Number> questoes = JsonPath.read(tentativa, "$.questoes[*].id");
        int certas = 0;
        for (Number q : questoes) {
            Map<String, Object> gabarito = json.readValue(banco.queryForObject(
                "SELECT gabarito::text FROM tb_questao WHERE id = ?", String.class, q.longValue()), Map.class);
            Map<String, Object> resposta = new HashMap<>();
            if (gabarito.containsKey("correta")) {
                resposta.put("alternativa", gabarito.get("correta"));
            } else {
                Map<String, String> campos = new HashMap<>();
                ((Map<String, Map<String, Object>>) gabarito.get("esperados")).forEach((campo, esperado) ->
                    campos.put(campo, esperado.containsKey("valor") ? String.valueOf(esperado.get("valor")).replace('.', ',')
                        : ((List<String>) esperado.get("aceitas")).getFirst().toUpperCase()));
                resposta.put("campos", campos);
            }
            String correcao = mvc.perform(post("/api/v1/tentativas/" + id + "/questoes/" + q + "/verificacao")
                    .header("Authorization", estudante).contentType(MediaType.APPLICATION_JSON)
                    .content(json.writeValueAsString(resposta)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            certas += Boolean.TRUE.equals(JsonPath.read(correcao, "$.correta")) ? 1 : 0;
        }
        return certas;
    }

    private String iniciar(String corpo) throws Exception {
        return mvc.perform(post("/api/v1/tentativas").header("Authorization", estudante)
                .contentType(MediaType.APPLICATION_JSON).content(corpo))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private long aula(String chave) {
        return banco.queryForObject("SELECT id FROM tb_aula WHERE chave = ?", Long.class, chave);
    }
}
