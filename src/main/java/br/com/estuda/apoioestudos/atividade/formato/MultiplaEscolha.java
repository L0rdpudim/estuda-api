package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.textos;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonView;

/**
 * De 3 a 5 alternativas em ordem fixa (A, B, C…), com exatamente uma correta (D8).
 * Com duas opções, use {@link VerdadeiroFalso} (D10).
 */
public record MultiplaEscolha(
    @JsonView(DefinicaoQuestao.Estrutura.class) List<String> alternativas,
    @JsonView(DefinicaoQuestao.Gabarito.class) String correta
) implements DefinicaoQuestao {

    public MultiplaEscolha {
        exigir(alternativas == null || alternativas.size() != 2,
            "Questões com duas opções usam o formato verdadeiro ou falso.");
        alternativas = textos(alternativas, 3, 5, "Alternativas");
        char ultima = (char) ('A' + alternativas.size() - 1);
        exigir(correta != null && correta.length() == 1 && correta.charAt(0) >= 'A' && correta.charAt(0) <= ultima,
            "A alternativa correta deve ser uma letra de A a " + ultima + ".");
    }

    @Override
    public Correcao corrigir(Resposta resposta) {
        boolean certa = resposta.alternativa() != null && correta.equalsIgnoreCase(resposta.alternativa().strip());
        return new Correcao(Map.of("alternativa", certa), Map.of("alternativa", correta));
    }

    @Override
    public FormatoQuestao formato() {
        return FormatoQuestao.MULTIPLA_ESCOLHA;
    }
}
