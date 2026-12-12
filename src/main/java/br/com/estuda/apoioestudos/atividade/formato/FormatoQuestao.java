package br.com.estuda.apoioestudos.atividade.formato;

public enum FormatoQuestao {
    MULTIPLA_ESCOLHA(MultiplaEscolha.class, true),
    VERDADEIRO_FALSO(VerdadeiroFalso.class, true),
    TABELA(Tabela.class, false),
    INTERATIVA(Interativa.class, false);

    private final Class<? extends DefinicaoQuestao> tipo;
    private final boolean permitidoEmAula;

    FormatoQuestao(Class<? extends DefinicaoQuestao> tipo, boolean permitidoEmAula) {
        this.tipo = tipo;
        this.permitidoEmAula = permitidoEmAula;
    }

    public Class<? extends DefinicaoQuestao> tipo() {
        return tipo;
    }

    /** Questões fixas das aulas são de múltipla escolha ou verdadeiro ou falso (RN-022, D10). */
    public boolean permitidoEmAula() {
        return permitidoEmAula;
    }
}
