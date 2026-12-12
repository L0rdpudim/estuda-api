package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.textos;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonView;

/** "Marque todas as corretas": cada opção conta como um campo na correção (D2, D6). */
public record SelecaoMultipla(
    @JsonView(DefinicaoQuestao.Estrutura.class) List<String> opcoes,
    @JsonView(DefinicaoQuestao.Gabarito.class) List<Integer> corretas
) implements Interativa {

    public SelecaoMultipla {
        opcoes = textos(opcoes, 2, 10, "Opções");
        int total = opcoes.size();
        exigir(corretas != null && !corretas.isEmpty(), "Marque pelo menos uma opção correta.");
        exigir(corretas.stream().allMatch(p -> p != null && p >= 1 && p <= total),
            "As opções corretas são posições de 1 a " + total + ".");
        corretas = corretas.stream().distinct().sorted().toList();
    }
}
