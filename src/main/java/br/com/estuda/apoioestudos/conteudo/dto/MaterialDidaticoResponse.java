package br.com.estuda.apoioestudos.conteudo.dto;

import br.com.estuda.apoioestudos.conteudo.entity.TipoMaterialDidatico;

public record MaterialDidaticoResponse(
    Long id,
    TipoMaterialDidatico tipo,
    String titulo,
    String conteudo,
    String url,
    int ordem
) {
}
