package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;

import com.fasterxml.jackson.annotation.JsonView;

/** Uma afirmação no enunciado; o estudante responde verdadeiro ou falso (D10). */
public record VerdadeiroFalso(
    @JsonView(DefinicaoQuestao.Gabarito.class) Boolean resposta
) implements DefinicaoQuestao {

    public VerdadeiroFalso {
        exigir(resposta != null, "Informe se a afirmação é verdadeira ou falsa.");
    }

    @Override
    public FormatoQuestao formato() {
        return FormatoQuestao.VERDADEIRO_FALSO;
    }
}
