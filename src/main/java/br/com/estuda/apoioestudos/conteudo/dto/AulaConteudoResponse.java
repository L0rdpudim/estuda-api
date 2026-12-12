package br.com.estuda.apoioestudos.conteudo.dto;

import java.util.List;

public record AulaConteudoResponse(
    Long id,
    String chave,
    String titulo,
    String descricao,
    int ordem,
    Long disciplinaId,
    List<MaterialDidaticoResponse> materiais
) {
}
