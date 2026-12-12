package br.com.estuda.apoioestudos.atividade.formato;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Resultado da correção (D6): cada campo certo ou errado e o gabarito a exibir depois da
 * verificação (D7). A questão só está correta com todos os campos certos; a nota é a fração.
 */
public record Correcao(Map<String, Boolean> campos, Map<String, Object> gabarito) {

    public int acertos() {
        return (int) campos.values().stream().filter(Boolean::booleanValue).count();
    }

    public int total() {
        return campos.size();
    }

    public boolean correta() {
        return acertos() == total();
    }

    public BigDecimal nota() {
        return BigDecimal.valueOf(acertos()).divide(BigDecimal.valueOf(total()), 2, RoundingMode.HALF_UP);
    }
}
