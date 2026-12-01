package br.com.estuda.apoioestudos.conteudo.dto;

public record DisciplinaResponse(
    Long id,
    String nome,
    String descricao,
    int ordem,
    Long anoEscolarId
) {
}
