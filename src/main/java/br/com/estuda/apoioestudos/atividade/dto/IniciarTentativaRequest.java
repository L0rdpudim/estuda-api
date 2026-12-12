package br.com.estuda.apoioestudos.atividade.dto;

import jakarta.validation.constraints.NotNull;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/**
 * {@code AULA} pede {@code aulaId}; {@code PRATICA} pede {@code disciplinaId} (e, opcional, {@code quantidade}).
 * {@code ENEM} pede {@code provaEnemId} (prova completa, ou só uma disciplina dela com {@code disciplinaId})
 * ou só {@code disciplinaId} (sorteio entre as questões do ENEM da disciplina, RN-029 a RN-031).
 */
public record IniciarTentativaRequest(@NotNull TipoAtividade tipo, Long aulaId, Long disciplinaId, Long provaEnemId,
    Integer quantidade) {
}
