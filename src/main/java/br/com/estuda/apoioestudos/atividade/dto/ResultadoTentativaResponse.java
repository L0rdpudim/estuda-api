package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.estuda.apoioestudos.atividade.entity.Tentativa;

/** Resultado da tentativa finalizada: não verificadas contam como erradas (D6). */
public record ResultadoTentativaResponse(
    Long id,
    int acertos,
    int total,
    int verificadas,
    BigDecimal nota,
    Instant finalizadaEm
) {

    public static ResultadoTentativaResponse de(Tentativa tentativa, int verificadas) {
        return new ResultadoTentativaResponse(tentativa.getId(), tentativa.getAcertos(), tentativa.getTotal(),
            verificadas, tentativa.getNota(), tentativa.getFinalizadaEm());
    }
}
