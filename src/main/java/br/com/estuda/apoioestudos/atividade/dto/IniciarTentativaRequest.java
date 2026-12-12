package br.com.estuda.apoioestudos.atividade.dto;

import jakarta.validation.constraints.NotNull;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/** {@code AULA} pede {@code aulaId}; {@code PRATICA} pede {@code disciplinaId} (e, opcional, {@code quantidade}). */
public record IniciarTentativaRequest(
    @NotNull TipoAtividade tipo,
    Long aulaId,
    Long disciplinaId,
    Integer quantidade
) {
}
