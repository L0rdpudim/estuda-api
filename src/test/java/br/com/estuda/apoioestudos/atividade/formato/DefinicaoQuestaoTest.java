package br.com.estuda.apoioestudos.atividade.formato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.estuda.apoioestudos.atividade.formato.Tabela.Celula;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.TipoCampo;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.ValorEsperado;

class DefinicaoQuestaoTest {

    @Test
    @DisplayName("Múltipla escolha: 3 a 5 alternativas distintas e uma letra correta válida; duas opções = V/F (D8, D10)")
    void multiplaEscolha() {
        assertThat(new MultiplaEscolha(List.of(" 2 ", "3", "4"), "C").alternativas()).containsExactly("2", "3", "4");
        assertThatThrownBy(() -> new MultiplaEscolha(List.of("Sim", "Não"), "A"))
            .hasMessageContaining("verdadeiro ou falso");
        assertThatThrownBy(() -> new MultiplaEscolha(List.of("a", "b", "c", "d", "e", "f"), "A"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MultiplaEscolha(List.of("a", "b", "c"), "D")).hasMessageContaining("A a C");
        assertThatThrownBy(() -> new MultiplaEscolha(List.of("Água", "agua ", "c"), "A")).hasMessageContaining("repetidos");
        assertThatThrownBy(() -> new VerdadeiroFalso(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Tabela: gabarito com exatamente um valor por campo, do tipo do campo (D1, D3, D4)")
    void tabela() {
        var linhas = List.of(
            List.of(Celula.fixa("1"), Celula.campo("d1", TipoCampo.NUMERO)),
            List.of(Celula.fixa("2"), Celula.campo("nome", TipoCampo.TEXTO))
        );
        var cabecalho = List.of("Tempo (s)", "Distância (m)");
        var ok = new Tabela(cabecalho, linhas,
            Map.of("d1", ValorEsperado.numero("5", null), "nome", ValorEsperado.texto("ferro")));
        assertThat(ok.esperados().get("d1").tolerancia()).isEqualByComparingTo(BigDecimal.ZERO);

        assertThatThrownBy(() -> new Tabela(cabecalho, linhas, Map.of("d1", ValorEsperado.numero("5", null))))
            .hasMessageContaining("exatamente um valor");
        assertThatThrownBy(() -> new Tabela(cabecalho, linhas,
            Map.of("d1", ValorEsperado.texto("5"), "nome", ValorEsperado.texto("ferro"))))
            .hasMessageContaining("não combina");
        assertThatThrownBy(() -> new Tabela(cabecalho,
            List.of(List.of(Celula.campo("x", TipoCampo.NUMERO), Celula.campo("x", TipoCampo.NUMERO))),
            Map.of("x", ValorEsperado.numero("1", null)))).hasMessageContaining("repetido");
        assertThatThrownBy(() -> new Tabela(cabecalho, List.of(List.of(Celula.fixa("1"))), Map.of()))
            .hasMessageContaining("2 células");
        assertThatThrownBy(() -> ValorEsperado.numero("1", "-0.1")).hasMessageContaining("negativa");
        assertThatThrownBy(() -> new Celula("a", "c1", TipoCampo.TEXTO)).hasMessageContaining("texto fixo ou um campo");
        assertThatThrownBy(() -> Celula.campo("C 1", TipoCampo.TEXTO)).hasMessageContaining("Identificador");
    }

    @Test
    @DisplayName("Interativa: deslizante com esperado no intervalo; seleção com posições válidas (D2)")
    void interativa() {
        var d = new Deslizante("Ângulo", BigDecimal.ZERO, new BigDecimal("90"), BigDecimal.ONE, "°",
            new BigDecimal("45"), null);
        assertThat(d.formato()).isEqualTo(FormatoQuestao.INTERATIVA);
        assertThatThrownBy(() -> new Deslizante("Ângulo", BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.ONE, null,
            new BigDecimal("11"), null)).hasMessageContaining("entre o mínimo e o máximo");
        assertThatThrownBy(() -> new Deslizante("Ângulo", BigDecimal.ZERO, BigDecimal.TEN, new BigDecimal("2"), null,
            new BigDecimal("5"), null)).hasMessageContaining("não é alcançável");
        assertThat(new Deslizante("Ângulo", BigDecimal.ZERO, BigDecimal.TEN, new BigDecimal("2"), null,
            new BigDecimal("5"), BigDecimal.ONE).esperado()).isEqualByComparingTo("5");
        assertThat(new SelecaoMultipla(List.of("2", "3", "4"), List.of(2, 1, 2)).corretas()).containsExactly(1, 2);
        assertThatThrownBy(() -> new SelecaoMultipla(List.of("2", "3"), List.of(3))).hasMessageContaining("1 a 2");
        assertThatThrownBy(() -> new SelecaoMultipla(List.of("2", "3"), List.of())).hasMessageContaining("pelo menos uma");
    }
}
