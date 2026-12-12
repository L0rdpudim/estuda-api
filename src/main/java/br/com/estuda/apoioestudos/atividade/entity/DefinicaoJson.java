package br.com.estuda.apoioestudos.atividade.entity;

import br.com.estuda.apoioestudos.atividade.formato.DefinicaoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.FormatoQuestao;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Divide a definição em estrutura e gabarito (colunas JSONB separadas) e a remonta para a correção. */
final class DefinicaoJson {

    private static final JsonMapper JSON = JsonMapper.builder()
        .enable(MapperFeature.DEFAULT_VIEW_INCLUSION)
        .build();

    private DefinicaoJson() {
    }

    static String estrutura(DefinicaoQuestao definicao) {
        return escrever(definicao, DefinicaoQuestao.Estrutura.class);
    }

    static String gabarito(DefinicaoQuestao definicao) {
        return escrever(definicao, DefinicaoQuestao.Gabarito.class);
    }

    static DefinicaoQuestao ler(FormatoQuestao formato, String estrutura, String gabarito) {
        ObjectNode completo = (ObjectNode) JSON.readTree(estrutura);
        completo.setAll((ObjectNode) JSON.readTree(gabarito));
        return JSON.treeToValue(completo, formato.tipo());
    }

    private static String escrever(DefinicaoQuestao definicao, Class<?> visao) {
        return JSON.writerWithView(visao).forType(definicao.formato().tipo()).writeValueAsString(definicao);
    }
}
