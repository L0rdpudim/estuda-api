package br.com.estuda.apoioestudos.personalizacao.dto;

import java.util.Set;

import br.com.estuda.apoioestudos.personalizacao.entity.Metodologia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Respostas do questionário (RN-017). Só o interesse no ENEM é obrigatório; as disciplinas de interesse
 * são do ano escolhido. Listas ausentes valem como vazias.
 */
public record PreferenciasRequest(
    Long anoEscolarId,
    @Size(max = 20) Set<@NotNull Long> disciplinaIds,
    @Size(max = 3) Set<@NotNull Metodologia> metodologias,
    @NotNull Boolean interesseEnem
) {
    public PreferenciasRequest {
        disciplinaIds = disciplinaIds == null ? Set.of() : disciplinaIds;
        metodologias = metodologias == null ? Set.of() : metodologias;
    }
}
