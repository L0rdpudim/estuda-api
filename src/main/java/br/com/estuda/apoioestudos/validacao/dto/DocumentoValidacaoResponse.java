package br.com.estuda.apoioestudos.validacao.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Metadados de um documento para a equipe. Vem de uma consulta que não traz o conteúdo cifrado (até 5 MB
 * por arquivo): o conteúdo só sai pelo download. {@code disponivel} é falso depois da exclusão (R6).
 */
public record DocumentoValidacaoResponse(@JsonIgnore Long solicitacaoId, Long id, String tipoConteudo, int tamanho,
    String hashSha256, boolean disponivel) {}
