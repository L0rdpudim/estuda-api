package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.textos;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /** Cada opção é um campo: certo se marcou uma correta ou deixou de marcar uma errada (D2). */
    @Override
    public Correcao corrigir(Resposta resposta) {
        var marcadas = new HashSet<>(resposta.opcoesMarcadas());
        var campos = new LinkedHashMap<String, Boolean>();
        for (int posicao = 1; posicao <= opcoes.size(); posicao++) {
            campos.put(String.valueOf(posicao), corretas.contains(posicao) == marcadas.contains(posicao));
        }
        return new Correcao(campos, Map.of("corretas", corretas));
    }
}
