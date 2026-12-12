package br.com.estuda.apoioestudos.atividade.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/** Página de uma listagem, com o formato estável (não expõe a classe de paginação do Spring). */
public record PaginaResponse<T>(List<T> itens, int pagina, int totalPaginas, long totalItens) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }
}
