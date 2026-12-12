package br.com.estuda.apoioestudos.atividade.dto;

import java.time.Instant;
import java.util.List;

import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;

/** Tentativa iniciada, com as questões apresentadas na ordem (sem gabarito). */
public record TentativaResponse(Long id, TipoAtividade tipo, Instant iniciadaEm, List<QuestaoResponse> questoes) {
}
