package br.com.estuda.apoioestudos.atividade.dto;

/** Disciplina com questões publicadas do ENEM, para o filtro por disciplina (RN-030). */
public record DisciplinaEnemResponse(Long id, String nome, long questoes) {
}
