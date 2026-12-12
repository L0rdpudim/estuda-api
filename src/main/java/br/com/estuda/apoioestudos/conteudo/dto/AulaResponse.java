package br.com.estuda.apoioestudos.conteudo.dto;

public record AulaResponse(Long id, String chave, String titulo, String descricao, int ordem, Long disciplinaId) {
}
