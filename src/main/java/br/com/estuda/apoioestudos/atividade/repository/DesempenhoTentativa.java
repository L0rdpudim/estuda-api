package br.com.estuda.apoioestudos.atividade.repository;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/** Uma tentativa resumida para o cálculo dos indicadores; {@code somaNotas} soma as notas das questões verificadas. */
public record DesempenhoTentativa(Long id, TipoAtividade tipo, Long aulaId, Long disciplinaId, Instant iniciadaEm,
    Instant finalizadaEm, Integer total, BigDecimal nota, BigDecimal somaNotas) {

    public DesempenhoTentativa {
        somaNotas = somaNotas == null ? BigDecimal.ZERO : somaNotas;
    }

    public boolean finalizada() {
        return finalizadaEm != null;
    }
}
