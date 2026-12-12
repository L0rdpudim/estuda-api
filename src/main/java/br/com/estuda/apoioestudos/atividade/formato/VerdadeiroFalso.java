package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonView;

/** Uma afirmação no enunciado; o estudante responde verdadeiro ou falso (D10). */
public record VerdadeiroFalso(
    @JsonView(DefinicaoQuestao.Gabarito.class) Boolean resposta
) implements DefinicaoQuestao {

    public VerdadeiroFalso {
        exigir(resposta != null, "Informe se a afirmação é verdadeira ou falsa.");
    }

    @Override
    public Correcao corrigir(Resposta resposta) {
        return new Correcao(Map.of("resposta", this.resposta.equals(resposta.resposta())), Map.of("resposta", this.resposta));
    }

    @Override
    public FormatoQuestao formato() {
        return FormatoQuestao.VERDADEIRO_FALSO;
    }
}
