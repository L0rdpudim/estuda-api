package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.numero;

import java.math.BigDecimal;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonView;

/** Controle deslizante entre mínimo e máximo; corrigido como número com tolerância (D2, D3). */
public record Deslizante(
    @JsonView(DefinicaoQuestao.Estrutura.class) String rotulo,
    @JsonView(DefinicaoQuestao.Estrutura.class) BigDecimal minimo,
    @JsonView(DefinicaoQuestao.Estrutura.class) BigDecimal maximo,
    @JsonView(DefinicaoQuestao.Estrutura.class) BigDecimal passo,
    @JsonView(DefinicaoQuestao.Estrutura.class) String unidade,
    @JsonView(DefinicaoQuestao.Gabarito.class) BigDecimal esperado,
    @JsonView(DefinicaoQuestao.Gabarito.class) BigDecimal tolerancia
) implements Interativa {

    public Deslizante {
        rotulo = Validacao.texto(rotulo, "O rótulo do controle");
        unidade = Validacao.textoOpcional(unidade);
        exigir(numero(minimo, "O mínimo").compareTo(numero(maximo, "O máximo")) < 0, "O mínimo deve ser menor que o máximo.");
        exigir(numero(passo, "O passo").signum() > 0, "O passo deve ser positivo.");
        exigir(numero(esperado, "O valor esperado").compareTo(minimo) >= 0 && esperado.compareTo(maximo) <= 0,
            "O valor esperado deve estar entre o mínimo e o máximo.");
        tolerancia = tolerancia == null ? BigDecimal.ZERO : tolerancia;
        exigir(tolerancia.signum() >= 0, "A tolerância não pode ser negativa.");
        // O controle só para em mínimo + k × passo: a resposta certa precisa ser alcançável.
        BigDecimal resto = esperado.subtract(minimo).remainder(passo);
        exigir(resto.min(passo.subtract(resto)).compareTo(tolerancia) <= 0,
            "O valor esperado não é alcançável com esse passo: ajuste o passo ou a tolerância.");
    }

    @Override
    public Correcao corrigir(Resposta resposta) {
        return new Correcao(
            Map.of("valor", Validacao.numeroConfere(resposta.campos().get("valor"), esperado, tolerancia)),
            Map.of("valor", esperado.toPlainString()));
    }
}
