package br.com.estuda.apoioestudos.atividade.formato;

/**
 * Conteúdo de uma questão em um dos formatos do MVP (DT-005, nota "Formatos de questão e correção").
 * Cada componente é marcado com uma visão: {@link Estrutura} é o que o estudante vê antes de
 * responder; {@link Gabarito} só é lido pela correção no backend (RN-026). Os records validam
 * tudo no construtor, então uma definição incoerente nunca é criada nem lida do banco.
 */
public sealed interface DefinicaoQuestao
    permits MultiplaEscolha, VerdadeiroFalso, Tabela, Interativa {

    /** Visão JSON do que o estudante vê. */
    interface Estrutura {
    }

    /** Visão JSON do gabarito; nunca vai para o estudante antes da verificação. */
    interface Gabarito {
    }

    FormatoQuestao formato();

    /** Corrige no backend (RN-026); o frontend nunca envia a nota. */
    Correcao corrigir(Resposta resposta);
}
