package br.com.estuda.apoioestudos.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** CORS da API pública só para o endereço exato do site (#024). */
@SpringBootTest(properties = "app.cors.origens=http://localhost:5500")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CorsTest {

    private static final String SITE = "http://localhost:5500";

    @Autowired private MockMvc mvc;

    @Test
    @DisplayName("O site faz preflight com Authorization e lê as respostas; sem credenciais de navegador")
    void sitePermitido() throws Exception {
        mvc.perform(options("/api/v1/tentativas").header("Origin", SITE)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", SITE))
            .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        // PUT: atualizar as preferências do questionário (#017).
        mvc.perform(options("/api/v1/preferencias").header("Origin", SITE)
                .header("Access-Control-Request-Method", "PUT")
                .header("Access-Control-Request-Headers", "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", SITE));
        mvc.perform(get("/api/v1/catalogo/etapas").header("Origin", SITE))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", SITE));
    }

    @Test
    @DisplayName("Outra origem, outro esquema ou outra porta são recusados")
    void outrasOrigens() throws Exception {
        for (String origem : List.of("http://evil.example", "https://localhost:5500", "http://localhost:5501")) {
            mvc.perform(options("/api/v1/catalogo/etapas").header("Origin", origem)
                    .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        }
        mvc.perform(options("/api/v1/tentativas").header("Origin", SITE)
                .header("Access-Control-Request-Method", "DELETE"))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Curinga ou endereço com caminho na configuração impedem a aplicação de subir")
    void configuracaoInvalida() {
        assertThatThrownBy(() -> SecurityConfig.cors(List.of("*"))).hasMessageContaining("Origem de CORS inválida");
        assertThatThrownBy(() -> SecurityConfig.cors(List.of("http://localhost:5500/app")))
            .isInstanceOf(IllegalStateException.class);
    }
}
