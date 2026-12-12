package br.com.estuda.apoioestudos.atividade.repository;

/** Aula publicada com ao menos uma questão publicada: só essas contam no progresso (P2). */
public record AulaComQuestoes(Long disciplinaId, Long id, String titulo, int ordem) {
}
