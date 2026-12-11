package br.com.estuda.apoioestudos.conteudo.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MaterialDidaticoTest {

    private final Aula aula = new EtapaEnsino("Ensino Médio", 1)
        .adicionarAnoEscolar("1º ano", 1)
        .adicionarDisciplina("Física", 1)
        .adicionarAula("Cinemática", null, 1);

    @Test
    @DisplayName("Aceita URL http(s), aparando espaços")
    void aceitaUrlHttp() {
        assertThat(aula.adicionarMaterialVideo("Vídeo", "  https://example.com/v  ", 1).getUrl())
            .isEqualTo("https://example.com/v");
    }

    @ParameterizedTest
    @ValueSource(strings = {"javascript:alert(1)", "data:text/html,<b>x</b>", "ftp://example.com", "example.com"})
    @DisplayName("Rejeita URLs que não sejam http(s), evitando XSS no frontend")
    void rejeitaEsquemasInseguros(String url) {
        assertThatThrownBy(() -> aula.adicionarMaterialVideo("Vídeo", url, 1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("http");
    }
}
