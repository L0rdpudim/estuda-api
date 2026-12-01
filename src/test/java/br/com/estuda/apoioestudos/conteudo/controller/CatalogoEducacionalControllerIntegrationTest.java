package br.com.estuda.apoioestudos.conteudo.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CatalogoEducacionalControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EtapaEnsinoRepository etapaEnsinoRepository;

    private Long etapaId;
    private Long anoId;
    private Long disciplinaId;
    private Long aulaId;
    private String token;

    @BeforeEach
    void prepararCatalogoEAutenticacao() throws Exception {
        EtapaEnsino etapa = new EtapaEnsino("Ensino Fundamental", 1);
        var ano = etapa.adicionarAnoEscolar("6º ano", 1);
        var disciplina = ano.adicionarDisciplina("Ciências", 1);
        var aula = disciplina.adicionarAula("Sistema Solar", "Planetas e movimentos.", 1);
        aula.adicionarMaterialTexto("Resumo", "A Terra orbita o Sol.", 1);
        aula.adicionarMaterialVideo("Vídeo", "https://example.com/sistema-solar", 2);

        EtapaEnsino salva = etapaEnsinoRepository.saveAndFlush(etapa);
        etapaId = salva.getId();
        anoId = salva.getAnosEscolares().get(0).getId();
        disciplinaId = salva.getAnosEscolares().get(0).getDisciplinas().get(0).getId();
        aulaId = salva.getAnosEscolares().get(0).getDisciplinas().get(0).getAulas().get(0).getId();

        String resposta = mockMvc.perform(post("/api/v1/auth/cadastro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "nome": "Estudante do catálogo",
                      "email": "catalogo-%s@example.com",
                      "senha": "senha-segura-123",
                      "tipoPerfil": "ESTUDANTE"
                    }
                    """.formatted(System.nanoTime())))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        token = new com.fasterxml.jackson.databind.ObjectMapper()
            .readTree(resposta).get("token").asText();
    }

    @Test
    @DisplayName("Navega pela hierarquia e consulta os materiais da aula")
    void navegaPeloCatalogo() throws Exception {
        String autorizacao = "Bearer " + token;

        mockMvc.perform(get("/api/v1/estudantes/catalogo/etapas").header("Authorization", autorizacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(etapaId))
            .andExpect(jsonPath("$[0].nome").value("Ensino Fundamental"));

        mockMvc.perform(get("/api/v1/estudantes/catalogo/etapas/{id}/anos", etapaId)
                .header("Authorization", autorizacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(anoId));

        mockMvc.perform(get("/api/v1/estudantes/catalogo/anos/{id}/disciplinas", anoId)
                .header("Authorization", autorizacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(disciplinaId));

        mockMvc.perform(get("/api/v1/estudantes/catalogo/disciplinas/{id}/aulas", disciplinaId)
                .header("Authorization", autorizacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(aulaId))
            .andExpect(jsonPath("$[0].titulo").value("Sistema Solar"));

        mockMvc.perform(get("/api/v1/estudantes/catalogo/aulas/{id}", aulaId)
                .header("Authorization", autorizacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.materiais").isArray())
            .andExpect(jsonPath("$.materiais.length()").value(2))
            .andExpect(jsonPath("$.materiais[0].tipo").value("TEXTO"));
    }

    @Test
    @DisplayName("Retorna 404 para recursos do catálogo inexistentes")
    void retornaNotFoundParaIdsInexistentes() throws Exception {
        String autorizacao = "Bearer " + token;

        mockMvc.perform(get("/api/v1/estudantes/catalogo/etapas/999999/anos")
                .header("Authorization", autorizacao))
            .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/estudantes/catalogo/anos/999999/disciplinas")
                .header("Authorization", autorizacao))
            .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/estudantes/catalogo/disciplinas/999999/aulas")
                .header("Authorization", autorizacao))
            .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/estudantes/catalogo/aulas/999999")
                .header("Authorization", autorizacao))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Exige autenticação para consultar o catálogo")
    void exigeAutenticacao() throws Exception {
        mockMvc.perform(get("/api/v1/estudantes/catalogo/etapas"))
            .andExpect(status().isUnauthorized());
    }
}
