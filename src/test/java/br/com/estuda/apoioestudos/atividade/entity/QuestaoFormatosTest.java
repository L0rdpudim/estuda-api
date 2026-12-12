package br.com.estuda.apoioestudos.atividade.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.estuda.apoioestudos.atividade.formato.DefinicaoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.Deslizante;
import br.com.estuda.apoioestudos.atividade.formato.MultiplaEscolha;
import br.com.estuda.apoioestudos.atividade.formato.SelecaoMultipla;
import br.com.estuda.apoioestudos.atividade.formato.Tabela;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.Celula;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.TipoCampo;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.ValorEsperado;
import br.com.estuda.apoioestudos.atividade.formato.VerdadeiroFalso;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;

class QuestaoFormatosTest {

    static Stream<DefinicaoQuestao> exemplos() {
        return Stream.of(
            new MultiplaEscolha(List.of("2", "3", "4", "5"), "B"),
            new VerdadeiroFalso(false),
            new Tabela(List.of("Massa (g)", "Volume (cm³)", "Substância"),
                List.of(List.of(Celula.fixa("27"), Celula.campo("v1", TipoCampo.NUMERO),
                    Celula.campo("s1", TipoCampo.TEXTO))),
                Map.of("v1", ValorEsperado.numero("10", "0.05"), "s1", ValorEsperado.texto("alumínio", "Al"))),
            new Deslizante("Ângulo", BigDecimal.ZERO, new BigDecimal("90"), BigDecimal.ONE, "°",
                new BigDecimal("45"), new BigDecimal("2")),
            new SelecaoMultipla(List.of("2", "4", "7", "9"), List.of(1, 3))
        );
    }

    @ParameterizedTest
    @MethodSource("exemplos")
    @DisplayName("Estrutura e gabarito ficam separados e remontam a definição (D9, RN-026)")
    void separaERemontaDefinicao(DefinicaoQuestao definicao) {
        String estrutura = DefinicaoJson.estrutura(definicao);
        String gabarito = DefinicaoJson.gabarito(definicao);

        assertThat(estrutura).doesNotContain("\"correta\"", "\"resposta\"", "\"esperados\"", "\"esperado\"",
            "\"tolerancia\"", "\"corretas\"", "\"aceitas\"", "alumínio");
        assertThat(gabarito).doesNotContain("\"alternativas\"", "\"linhas\"", "\"opcoes\"", "\"rotulo\"");
        assertThat(DefinicaoJson.ler(definicao.formato(), estrutura, gabarito)).isEqualTo(definicao);
    }

    @Test
    @DisplayName("Questões de aula só aceitam múltipla escolha ou verdadeiro ou falso (RN-022)")
    void questaoDeAulaRecusaOutrosFormatos() {
        var aula = new EtapaEnsino("Ensino Médio", 1).adicionarAnoEscolar("1º ano", 1)
            .adicionarDisciplina("Física", 1).adicionarAula("Cinemática", null, 1);
        var deslizante = exemplos().filter(Deslizante.class::isInstance).findFirst().orElseThrow();

        assertThatThrownBy(() -> Questao.deAula(aula, 1, "Ajuste o ângulo.", null, deslizante))
            .hasMessageContaining("múltipla escolha ou verdadeiro ou falso");
        var vf = Questao.deAula(aula, 1, "A velocidade é vetorial.", null, new VerdadeiroFalso(true));
        assertThat(vf.getUso()).isEqualTo(UsoQuestao.AULA);
        assertThat(vf.getDisciplina()).isSameAs(aula.getDisciplina());
        assertThat(vf.getEstrutura()).isEqualTo("{}");
    }
}
