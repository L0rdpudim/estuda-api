package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.time.Instant;

import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/** Item do histórico: a tentativa aberta aparece como EM_ANDAMENTO, sem resultado (P6). */
public record TentativaResumoResponse(Long id, TipoAtividade tipo, String situacao, Long aulaId, String aula,
    Long disciplinaId, String disciplina, Long provaEnemId, String prova, Instant iniciadaEm, Instant finalizadaEm, Integer acertos, Integer total,
    BigDecimal nota) {

    /** Usado pela consulta do histórico. */
    public TentativaResumoResponse(Long id, TipoAtividade tipo, Long aulaId, String aula, Long disciplinaId,
        String disciplina, Long provaEnemId, String prova, Instant iniciadaEm, Instant finalizadaEm, Integer acertos,
        Integer total, BigDecimal nota) {
        this(id, tipo, situacao(finalizadaEm), aulaId, aula, disciplinaId, disciplina, provaEnemId, prova, iniciadaEm,
            finalizadaEm, acertos, total, nota);
    }

    static String situacao(Instant finalizadaEm) {
        return finalizadaEm == null ? "EM_ANDAMENTO" : "FINALIZADA";
    }
}
