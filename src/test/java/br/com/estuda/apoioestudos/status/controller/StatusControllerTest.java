package br.com.estuda.apoioestudos.status.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StatusControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("GET /api/v1/status é público e responde só status e mensagem (CT-002)")
    void statusPublicoSemDadosSensiveis() throws Exception {
        mvc.perform(get("/api/v1/status"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("online"))
            .andExpect(jsonPath("$.mensagem").value("API funcionando corretamente"))
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Método não permitido retorna 405 no formato padrão de erro (CT-003)")
    void metodoNaoPermitidoRetornaErroPadronizado() throws Exception {
        mvc.perform(post("/api/v1/status"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.mensagem").value("Método POST não permitido."));
    }
}
