package br.com.estuda.apoioestudos.atividade.formato;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * A interação acontece na tela, mas sempre resulta em valores comparáveis com o gabarito (D2).
 * Um componente novo entra como mais um record aqui, sem mudar o banco.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "componente")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Deslizante.class, name = "DESLIZANTE"),
    @JsonSubTypes.Type(value = SelecaoMultipla.class, name = "SELECAO_MULTIPLA")
})
public sealed interface Interativa extends DefinicaoQuestao permits Deslizante, SelecaoMultipla {

    @Override
    default FormatoQuestao formato() {
        return FormatoQuestao.INTERATIVA;
    }
}
