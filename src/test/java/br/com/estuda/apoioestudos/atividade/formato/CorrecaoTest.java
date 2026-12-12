package br.com.estuda.apoioestudos.atividade.formato;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.com.estuda.apoioestudos.atividade.formato.Tabela.Celula;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.TipoCampo;
import br.com.estuda.apoioestudos.atividade.formato.Tabela.ValorEsperado;

class CorrecaoTest {

    private static Resposta campos(Map<String, String> campos) {
        return new Resposta(null, null, campos, null);
    }

    private static final Tabela TABELA = new Tabela(List.of("Massa (g)", "Densidade (g/cm³)", "Substância"),
        List.of(List.of(Celula.fixa("27"), Celula.campo("d", TipoCampo.NUMERO), Celula.campo("s", TipoCampo.TEXTO)),
            List.of(Celula.fixa("10"), Celula.campo("g", TipoCampo.NUMERO), Celula.fixa("água"))),
        Map.of("d", ValorEsperado.numero("2.7", "0.05"), "s", ValorEsperado.texto("alumínio", "Al"),
            "g", ValorEsperado.numero("9.8", null)));

    @Test
    @DisplayName("Múltipla escolha e verdadeiro ou falso: certo, errado e sem resposta (D6, D8, D10)")
    void objetivas() {
        var me = new MultiplaEscolha(List.of("1", "2", "3"), "B");
        assertThat(me.corrigir(new Resposta(" b ", null, null, null)).correta()).isTrue();
        assertThat(me.corrigir(new Resposta("C", null, null, null)).correta()).isFalse();
        var vazia = me.corrigir(new Resposta(null, null, null, null));
        assertThat(vazia.correta()).isFalse();
        assertThat(vazia.nota()).isEqualByComparingTo("0");
        assertThat(vazia.gabarito()).containsEntry("alternativa", "B");

        var vf = new VerdadeiroFalso(false);
        assertThat(vf.corrigir(new Resposta(null, false, null, null)).correta()).isTrue();
        assertThat(vf.corrigir(new Resposta(null, true, null, null)).correta()).isFalse();
        assertThat(vf.corrigir(new Resposta(null, null, null, null)).correta()).isFalse();
    }

    @ParameterizedTest(name = "\"{0}\" → {1}")
    @CsvSource(delimiter = '|', value = {
        "2,7 | true", "2.7 | true", " 2,74 | true", "2,66 | true", "2,76 | false", "2,6 | false",
        "+2.70 | true", "2,7 g | false", "2.7.1 | false", "dois | false", "'' | false"})
    @DisplayName("Número: vírgula ou ponto, espaços ignorados, tolerância absoluta (D3, CT-032)")
    void numeroComTolerancia(String digitado, boolean esperado) {
        var correcao = TABELA.corrigir(campos(Map.of("d", digitado)));
        assertThat(correcao.campos().get("d")).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Tabela: texto normalizado, nota parcial, campo vazio errado e gabarito na ordem da grade (D4-D6)")
    void tabela() {
        var parcial = TABELA.corrigir(campos(Map.of("d", "2,7", "s", "  ALUMINIO ")));
        assertThat(parcial.campos()).containsExactly(Map.entry("d", true), Map.entry("s", true), Map.entry("g", false));
        assertThat(parcial.correta()).isFalse();
        assertThat(parcial.nota()).isEqualByComparingTo("0.67");
        assertThat(parcial.gabarito()).containsExactly(
            Map.entry("d", "2.7"), Map.entry("s", "alumínio"), Map.entry("g", "9.8"));

        var completa = TABELA.corrigir(campos(Map.of("d", "2.7", "s", "al", "g", "9,8")));
        assertThat(completa.correta()).isTrue();
        assertThat(completa.nota()).isEqualByComparingTo("1");
        assertThat(TABELA.corrigir(campos(Map.of("s", "ferro"))).acertos()).isZero();
    }

    @Test
    @DisplayName("Interativas: deslizante com tolerância e seleção múltipla opção a opção (D2, CT-033)")
    void interativas() {
        var deslizante = new Deslizante("Ângulo", BigDecimal.ZERO, new BigDecimal("90"), BigDecimal.ONE, "°",
            new BigDecimal("45"), BigDecimal.ONE);
        assertThat(deslizante.corrigir(campos(Map.of("valor", "46"))).correta()).isTrue();
        assertThat(deslizante.corrigir(campos(Map.of("valor", "47"))).correta()).isFalse();
        assertThat(deslizante.corrigir(campos(Map.of())).gabarito()).containsEntry("valor", "45");

        var selecao = new SelecaoMultipla(List.of("2", "4", "7", "9"), List.of(1, 3));
        assertThat(selecao.corrigir(new Resposta(null, null, null, List.of(3, 1))).correta()).isTrue();
        var parcial = selecao.corrigir(new Resposta(null, null, null, List.of(1, 2)));
        assertThat(parcial.campos()).containsExactly(
            Map.entry("1", true), Map.entry("2", false), Map.entry("3", false), Map.entry("4", true));
        assertThat(parcial.nota()).isEqualByComparingTo("0.5");
        assertThat(selecao.corrigir(new Resposta(null, null, null, null)).acertos()).isEqualTo(2);
    }
}
