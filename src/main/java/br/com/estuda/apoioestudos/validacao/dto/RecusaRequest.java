package br.com.estuda.apoioestudos.validacao.dto;

import br.com.estuda.apoioestudos.validacao.entity.MotivoRecusa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Recusa (R8): o motivo é obrigatório; a observação, só no motivo OUTRO. */
public record RecusaRequest(@NotNull MotivoRecusa motivo, @Size(max = 500) String observacao) {}
