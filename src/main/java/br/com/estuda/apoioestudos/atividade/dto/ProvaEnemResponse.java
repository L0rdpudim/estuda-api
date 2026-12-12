package br.com.estuda.apoioestudos.atividade.dto;

/** Prova do ENEM com o número de questões publicadas (RN-029). */
public record ProvaEnemResponse(Long id, short ano, String nome, long questoes) {
}
