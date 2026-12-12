package br.com.estuda.apoioestudos.atividade.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/** Uma tentativa resumida para o cálculo dos indicadores; {@code somaNotas} soma as notas das questões verificadas. */
public record DesempenhoTentativa(Long id, TipoAtividade tipo, Long aulaId, Long disciplinaId, Long provaEnemId,
    Instant iniciadaEm, Instant finalizadaEm, Integer total, BigDecimal nota, BigDecimal somaNotas) {

    public DesempenhoTentativa {
        somaNotas = somaNotas == null ? BigDecimal.ZERO : somaNotas;
    }

    public boolean finalizada() {
        return finalizadaEm != null;
    }

    /** Aula e prova do ENEM têm sempre as mesmas questões; prática e sorteio do ENEM, não. */
    public boolean questoesFixas() {
        return tipo == TipoAtividade.AULA || provaEnemId != null;
    }

    /** Identifica a atividade refeita: mesma aula, ou mesma prova com o mesmo filtro de disciplina. */
    public List<Object> atividade() {
        return Arrays.asList(tipo, aulaId, provaEnemId, disciplinaId);
    }
}
