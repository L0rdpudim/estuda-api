package br.com.estuda.apoioestudos.atividade.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.formato.FormatoQuestao;

/**
 * Questão como o estudante a vê antes de responder: sem gabarito e sem explicação (RN-026, D7).
 * {@code estrutura} vem da coluna que, por construção, não tem o gabarito.
 */
public record QuestaoResponse(
    Long id,
    FormatoQuestao formato,
    String enunciado,
    @JsonRawValue String estrutura
) {

    public static QuestaoResponse de(Questao questao) {
        return new QuestaoResponse(
            questao.getId(),
            questao.getFormato(),
            questao.getEnunciado(),
            questao.getEstrutura()
        );
    }
}
