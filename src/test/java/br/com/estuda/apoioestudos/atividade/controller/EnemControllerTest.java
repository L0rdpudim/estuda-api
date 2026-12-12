package br.com.estuda.apoioestudos.atividade.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import br.com.estuda.apoioestudos.atividade.entity.ProvaEnem;
import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.formato.VerdadeiroFalso;
import br.com.estuda.apoioestudos.atividade.repository.ProvaEnemRepository;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;

/**
 * Seção do ENEM (#013, RN-023, RN-029 a RN-032). Prova de 2023 com a questão 1 de Linguagens e as
 * 2 e 3 de Matemática (a 4 está em rascunho); prova de 2022 com uma de Matemática; a de 2021 não
 * tem questão publicada e não aparece.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EnemControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private EtapaEnsinoRepository etapas;
    @Autowired private ProvaEnemRepository provas;
    @Autowired private QuestaoRepository questoes;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private JwtService jwt;

    private Disciplina linguagens;
    private Disciplina matematica;
    private ProvaEnem de2023;
    private ProvaEnem de2022;
    private Questao q1;
    private Questao q2;
    private Questao q3;
    private Questao de2022q1;
    private String ana;
    private String professor;

    @BeforeEach
    void preparar() {
        var etapa = new EtapaEnsino("Ensino Médio", 1);
        var ano = etapa.adicionarAnoEscolar("3º ano", 1);
        linguagens = ano.adicionarDisciplina("Linguagens", 1);
        matematica = ano.adicionarDisciplina("Matemática", 2);
        etapas.saveAndFlush(etapa);
        de2023 = provas.save(new ProvaEnem(2023, "ENEM 2023 – 2º dia"));
        de2022 = provas.save(new ProvaEnem(2022, "ENEM 2022 – 2º dia"));
        var de2021 = provas.save(new ProvaEnem(2021, "ENEM 2021 – 2º dia"));
        q1 = publicada(Questao.doEnem(de2023, 1, linguagens, "Questão 1.", "Leia o texto.", new VerdadeiroFalso(true)));
        q3 = publicada(Questao.doEnem(de2023, 3, matematica, "Questão 3.", null, new VerdadeiroFalso(true)));
        q2 = publicada(Questao.doEnem(de2023, 2, matematica, "Questão 2.", null, new VerdadeiroFalso(true)));
        de2022q1 = publicada(Questao.doEnem(de2022, 1, matematica, "Questão de 2022.", null, new VerdadeiroFalso(true)));
        questoes.saveAll(List.of(q1, q3, q2, de2022q1,
            Questao.doEnem(de2023, 4, matematica, "Rascunho.", null, new VerdadeiroFalso(true)),
            Questao.doEnem(de2021, 1, matematica, "Rascunho de 2021.", null, new VerdadeiroFalso(true))));
        questoes.flush();
        ana = token("Ana", "ana@estuda.dev", TipoPerfil.ESTUDANTE);
        professor = token("Prof", "prof@estuda.dev", TipoPerfil.PROFESSOR);
    }

    private static Questao publicada(Questao questao) {
        questao.publicar();
        return questao;
    }

    private String token(String nome, String email, TipoPerfil tipo) {
        return "Bearer " + jwt.gerarToken(usuarios.saveAndFlush(new Usuario(nome, email, "hash", tipo)));
    }

    private ResultActions consultar(String url, String token) throws Exception {
        return mvc.perform(token == null ? get(url) : get(url).header("Authorization", token));
    }

    private ResultActions enviar(String url, String token, String corpo) throws Exception {
        return mvc.perform(post(url).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
            .content(corpo));
    }

    private String iniciar(String corpo) throws Exception {
        return enviar("/api/v1/tentativas", ana, corpo).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
    }

    /** Verifica as questões indicadas como verdadeiras e finaliza. */
    private long responderEFinalizar(String tentativa, List<Long> verificar) throws Exception {
        long id = ((Number) JsonPath.read(tentativa, "$.id")).longValue();
        for (long questao : verificar) {
            enviar("/api/v1/tentativas/" + id + "/questoes/" + questao + "/verificacao", ana, "{\"resposta\":true}")
                .andExpect(status().isOk());
        }
        enviar("/api/v1/tentativas/" + id + "/finalizacao", ana, "{}").andExpect(status().isOk());
        return id;
    }

    /** IDs das questões de uma tentativa ({@code $.questoes}) ou de uma lista de questões. */
    private List<Long> ids(String json) {
        String caminho = json.startsWith("[") ? "$[*].id" : "$.questoes[*].id";
        return JsonPath.<List<Number>>read(json, caminho).stream().map(Number::longValue).toList();
    }

    private static String corpo(ResultActions resposta) throws Exception {
        return resposta.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    @DisplayName("Provas por ano e disciplinas com questões publicadas (RN-029, RN-030); visitante 401 (RN-037)")
    void filtros() throws Exception {
        consultar("/api/v1/enem/provas", ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].ano").value(2023))
            .andExpect(jsonPath("$[0].questoes").value(3))
            .andExpect(jsonPath("$[1].ano").value(2022));
        consultar("/api/v1/enem/disciplinas", ana)
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].nome").value("Linguagens"))
            .andExpect(jsonPath("$[1].nome").value("Matemática"))
            .andExpect(jsonPath("$[1].questoes").value(3));
        consultar("/api/v1/enem/provas", null).andExpect(status().isUnauthorized());
        consultar("/api/v1/enem/provas", professor).andExpect(status().isOk());
        // Professor confere a resposta sem registro (RN-039).
        enviar("/api/v1/questoes/" + q1.getId() + "/verificacao", professor, "{\"resposta\":true}")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correta").value(true))
            .andExpect(jsonPath("$.explicacao").value("Leia o texto."));
    }

    @Test
    @DisplayName("Prova completa na ordem dos números, filtro por disciplina e sorteio, sem gabarito (RN-031)")
    void questoes() throws Exception {
        String prova = corpo(consultar("/api/v1/enem/provas/" + de2023.getId() + "/questoes", ana));
        assertThat(ids(prova)).containsExactly(q1.getId(), q2.getId(), q3.getId());
        assertThat(prova).doesNotContain("correta", "explicacao", "Leia o texto");
        assertThat(ids(corpo(consultar("/api/v1/enem/provas/" + de2023.getId() + "/questoes?disciplinaId="
            + matematica.getId(), ana)))).containsExactly(q2.getId(), q3.getId());
        consultar("/api/v1/enem/provas/999999/questoes", ana).andExpect(status().isNotFound());
        String sorteio = corpo(consultar("/api/v1/enem/disciplinas/" + matematica.getId() + "/questoes", ana));
        assertThat(ids(sorteio)).containsExactlyInAnyOrder(q2.getId(), q3.getId(), de2022q1.getId());
        // Fora da prova completa, a questão diz de qual prova é e o número dela.
        assertThat(JsonPath.<List<Integer>>read(sorteio, "$[?(@.id == " + de2022q1.getId() + ")].numero")).containsExactly(1);
        assertThat(JsonPath.<List<Number>>read(sorteio, "$[?(@.id == " + q3.getId() + ")].provaEnemId"))
            .extracting(Number::longValue).containsExactly(de2023.getId());
        consultar("/api/v1/enem/disciplinas/" + matematica.getId() + "/questoes?quantidade=46", ana)
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Tentativa do ENEM: prova completa e sorteio por disciplina, identificáveis no histórico (RN-032)")
    void tentativas() throws Exception {
        String prova = iniciar("{\"tipo\":\"ENEM\",\"provaEnemId\":" + de2023.getId() + "}");
        assertThat(ids(prova)).containsExactly(q1.getId(), q2.getId(), q3.getId());
        long id = responderEFinalizar(prova, List.of(q1.getId()));
        String sorteio = iniciar("{\"tipo\":\"ENEM\",\"disciplinaId\":" + matematica.getId() + ",\"quantidade\":2}");
        assertThat(ids(sorteio)).hasSize(2);

        consultar("/api/v1/tentativas?tipo=ENEM", ana)
            .andExpect(jsonPath("$.itens", hasSize(2)))
            .andExpect(jsonPath("$.itens[0].disciplina").value("Matemática"))
            .andExpect(jsonPath("$.itens[0].prova").value(nullValue()))
            .andExpect(jsonPath("$.itens[1].id").value(id))
            .andExpect(jsonPath("$.itens[1].prova").value("ENEM 2023 – 2º dia"))
            .andExpect(jsonPath("$.itens[1].disciplina").value(nullValue()))
            .andExpect(jsonPath("$.itens[1].nota").value(0.33));
        consultar("/api/v1/tentativas/" + id, ana).andExpect(jsonPath("$.provaEnemId").value(de2023.getId()));
        consultar("/api/v1/tentativas?tipo=AULA", ana).andExpect(jsonPath("$.itens", hasSize(0)));

        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"ENEM\"}")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("provaEnemId ou disciplinaId é obrigatório para este tipo de atividade."));
        enviar("/api/v1/tentativas", ana, "{\"tipo\":\"ENEM\",\"provaEnemId\":999999}").andExpect(status().isNotFound());
        enviar("/api/v1/tentativas", professor, "{\"tipo\":\"ENEM\",\"provaEnemId\":" + de2023.getId() + "}")
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Indicadores do ENEM separados (P7): 1ª tentativa da prova, sorteios todos, taxa por disciplina da questão")
    void progresso() throws Exception {
        responderEFinalizar(iniciar("{\"tipo\":\"ENEM\",\"provaEnemId\":" + de2023.getId() + "}"), List.of(q1.getId()));
        responderEFinalizar(iniciar("{\"tipo\":\"ENEM\",\"provaEnemId\":" + de2023.getId() + "}"),
            List.of(q1.getId(), q2.getId(), q3.getId()));
        String sorteio = iniciar("{\"tipo\":\"ENEM\",\"disciplinaId\":" + matematica.getId() + "}");
        responderEFinalizar(sorteio, ids(sorteio));

        consultar("/api/v1/progresso/enem", ana)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.atividadesRealizadas").value(3))
            // (1 de 3 da 1ª tentativa da prova + 3 de 3 do sorteio) ÷ 6 questões
            .andExpect(jsonPath("$.taxaDeAcerto").value(0.67))
            .andExpect(jsonPath("$.provas", hasSize(2)))
            .andExpect(jsonPath("$.provas[0].ano").value(2023))
            .andExpect(jsonPath("$.provas[0].situacao").value("CONCLUIDA"))
            .andExpect(jsonPath("$.provas[0].primeiroResultado").value(0.33))
            .andExpect(jsonPath("$.provas[0].melhorResultado").value(1.0))
            .andExpect(jsonPath("$.provas[0].ultimoResultado").value(1.0))
            .andExpect(jsonPath("$.provas[0].tentativas").value(2))
            .andExpect(jsonPath("$.provas[1].situacao").value("NAO_INICIADA"))
            // Linguagens: só a questão 1 (certa). Matemática: 2 e 3 sem resposta na prova + 3 certas no sorteio.
            .andExpect(jsonPath("$.disciplinas[0].nome").value("Linguagens"))
            .andExpect(jsonPath("$.disciplinas[0].questoes").value(1))
            .andExpect(jsonPath("$.disciplinas[0].taxaDeAcerto").value(1.0))
            .andExpect(jsonPath("$.disciplinas[1].nome").value("Matemática"))
            .andExpect(jsonPath("$.disciplinas[1].questoes").value(5))
            .andExpect(jsonPath("$.disciplinas[1].taxaDeAcerto").value(0.6));
        consultar("/api/v1/progresso", ana)
            .andExpect(jsonPath("$.atividadesRealizadas").value(0))
            .andExpect(jsonPath("$.disciplinas", hasSize(0)));
        consultar("/api/v1/progresso/enem", professor).andExpect(status().isForbidden());
    }
}
