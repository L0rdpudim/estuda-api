package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.util.Map;

import br.com.estuda.apoioestudos.atividade.formato.Correcao;

/** Resultado da verificação: só aqui aparecem o gabarito e a explicação (D6, D7). */
public record ResultadoVerificacaoResponse(
    boolean correta,
    BigDecimal nota,
    int acertos,
    int total,
    Map<String, Boolean> campos,
    Map<String, Object> gabarito,
    String explicacao
) {

    public static ResultadoVerificacaoResponse de(Correcao correcao, String explicacao) {
        return new ResultadoVerificacaoResponse(correcao.correta(), correcao.nota(), correcao.acertos(),
            correcao.total(), correcao.campos(), correcao.gabarito(), explicacao);
    }
}
