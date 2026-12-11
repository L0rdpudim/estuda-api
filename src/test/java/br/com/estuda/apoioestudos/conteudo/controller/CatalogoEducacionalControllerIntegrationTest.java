package br.com.estuda.apoioestudos.conteudo.controller;

import static org.hamcrest.Matchers.contains;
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

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CatalogoEducacionalControllerIntegrationTest {

    private static final String BASE = "/api/v1/catalogo";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EtapaEnsinoRepository etapaEnsinoRepository;

    private Long etapaId, anoId, disciplinaId, disciplinaSoRascunhoId, aulaId, rascunhoId;

    @BeforeEach
    void prepararCatalogo() {
        var etapa = new EtapaEnsino("Ensino Fundamental", 1);
        var ano = etapa.adicionarAnoEscolar("6º ano", 1);
        var ciencias = ano.adicionarDisciplina("Ciências", 1);
        var geografia = ano.adicionarDisciplina("Geografia", 2);

        var publicada = ciencias.adicionarAula("Sistema Solar", "Planetas e movimentos.", 1);
        publicada.adicionarMaterialTexto("Resumo", "A Terra orbita o Sol.", 1);
        publicada.adicionarMaterialVideo("Vídeo", "https://example.com/sistema-solar", 2);
        publicada.publicar();
        var rascunho = ciencias.adicionarAula("Eclipses", null, 2);
        geografia.adicionarAula("Relevo", null, 1);

        etapaEnsinoRepository.saveAndFlush(etapa);
        etapaId = etapa.getId();
        anoId = ano.getId();
        disciplinaId = ciencias.getId();
        disciplinaSoRascunhoId = geografia.getId();
        aulaId = publicada.getId();
        rascunhoId = rascunho.getId();
    }

    @Test
    @DisplayName("Visitante navega pela hierarquia e lê a aula publicada sem login")
    void visitanteNavegaSemLogin() throws Exception {
        mvc.perform(get(BASE + "/etapas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id == %d)].nome".formatted(etapaId))
                .value("Ensino Fundamental"));
        mvc.perform(get(BASE + "/etapas/{id}/anos", etapaId))
            .andExpect(jsonPath("$[0].id").value(anoId));
        mvc.perform(get(BASE + "/anos/{id}/disciplinas", anoId))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(disciplinaId));
        mvc.perform(get(BASE + "/aulas/{id}", aulaId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.materiais[*].tipo").value(contains("TEXTO", "VIDEO")));
    }

    @Test
    @DisplayName("Rascunhos não são listados e respondem 404 na consulta direta")
    void rascunhosNuncaSaoPublicos() throws Exception {
        mvc.perform(get(BASE + "/disciplinas/{id}/aulas", disciplinaId))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(aulaId));
        mvc.perform(get(BASE + "/disciplinas/{id}/aulas", disciplinaSoRascunhoId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(BASE + "/aulas/{id}", rascunhoId))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Retorna 404 para recursos do catálogo inexistentes")
    void retornaNotFoundParaIdsInexistentes() throws Exception {
        for (String rota : new String[] {
            "/etapas/999999/anos", "/anos/999999/disciplinas",
            "/disciplinas/999999/aulas", "/aulas/999999"}) {
            mvc.perform(get(BASE + rota)).andExpect(status().isNotFound());
        }
        // Rota pública inexistente: 404 (antes, o encaminhamento para /error virava 401).
        mvc.perform(get(BASE + "/rota-inexistente"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensagem").value("Recurso não encontrado."));
        mvc.perform(get(BASE + "/aulas/abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Parâmetro inválido: aulaId."));
    }

    @Test
    @DisplayName("Usuário autenticado também lê o catálogo; escrita não é pública")
    void autenticadoLeEEscritaExigeLogin() throws Exception {
        String resposta = mvc.perform(post("/api/v1/auth/cadastro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome": "Estudante", "email": "catalogo-%s@example.com",
                     "senha": "senha-segura-123", "tipoPerfil": "ESTUDANTE"}
                    """.formatted(System.nanoTime())))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String token = new ObjectMapper().readTree(resposta).get("token").asText();

        mvc.perform(get(BASE + "/aulas/{id}", aulaId).header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
        mvc.perform(post(BASE + "/etapas").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
    }
}
