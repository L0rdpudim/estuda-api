package br.com.estuda.apoioestudos.conteudo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AulaPublicacaoTest {

    private final Aula aula = new EtapaEnsino("Ensino Médio", 1)
        .adicionarAnoEscolar("1º ano", 1)
        .adicionarDisciplina("Física", 1)
        .adicionarAula("Cinemática", null, 1);

    @Test
    @DisplayName("Aula nova nasce como rascunho, sem data de publicação")
    void aulaNovaEhRascunho() {
        assertThat(aula.getSituacao()).isEqualTo(SituacaoPublicacao.RASCUNHO);
        assertThat(aula.getPublicadaEm()).isNull();
    }

    @Test
    @DisplayName("Publicar registra a data uma única vez")
    void publicarEhIdempotente() {
        aula.publicar();
        var primeiraPublicacao = aula.getPublicadaEm();
        aula.publicar();

        assertThat(aula.getSituacao()).isEqualTo(SituacaoPublicacao.PUBLICADO);
        assertThat(primeiraPublicacao).isNotNull().isEqualTo(aula.getPublicadaEm());
    }
}
