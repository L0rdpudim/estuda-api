package br.com.estuda.apoioestudos.atividade.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.entity.UsoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.FormatoQuestao;

/**
 * Questão como o estudante a vê antes de responder: sem gabarito e sem explicação (RN-026, D7).
 * {@code estrutura} vem da coluna que, por construção, não tem o gabarito. Nas questões do ENEM,
 * {@code provaEnemId} e {@code numero} identificam a prova e o número nela (nulos nas demais).
 */
public record QuestaoResponse(Long id, FormatoQuestao formato, Long provaEnemId, Integer numero, String enunciado,
    @JsonRawValue String estrutura) {

    public static QuestaoResponse de(Questao questao) {
        boolean doEnem = questao.getUso() == UsoQuestao.ENEM;
        return new QuestaoResponse(questao.getId(), questao.getFormato(),
            doEnem ? questao.getProvaEnem().getId() : null, doEnem ? questao.getOrdem() : null,
            questao.getEnunciado(), questao.getEstrutura());
    }
}
