package br.com.estuda.apoioestudos.atividade.formato;

import static br.com.estuda.apoioestudos.atividade.formato.Validacao.exigir;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.idCampo;
import static br.com.estuda.apoioestudos.atividade.formato.Validacao.textos;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonView;

/**
 * Grade com células fixas e campos a preencher (D1). A unidade fica no cabeçalho (D3) e cada
 * campo é corrigido na própria posição (D5). O gabarito tem um valor esperado por campo.
 */
public record Tabela(
    @JsonView(DefinicaoQuestao.Estrutura.class) List<String> cabecalho,
    @JsonView(DefinicaoQuestao.Estrutura.class) List<List<Celula>> linhas,
    @JsonView(DefinicaoQuestao.Gabarito.class) Map<String, ValorEsperado> esperados
) implements DefinicaoQuestao {

    public enum TipoCampo { NUMERO, TEXTO }

    /** Célula fixa ({@code texto}) ou campo a preencher ({@code campo} e {@code tipo}). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Celula(String texto, String campo, TipoCampo tipo) {

        public Celula {
            texto = Validacao.textoOpcional(texto);
            exigir((texto == null) != (campo == null), "Cada célula é um texto fixo ou um campo.");
            exigir((campo == null) == (tipo == null), "Todo campo precisa de um tipo (NUMERO ou TEXTO).");
            if (campo != null) {
                idCampo(campo);
            }
        }

        public static Celula fixa(String texto) {
            return new Celula(texto, null, null);
        }

        public static Celula campo(String id, TipoCampo tipo) {
            return new Celula(null, id, tipo);
        }
    }

    public Tabela {
        cabecalho = textos(cabecalho, 1, 10, "Cabeçalho");
        int colunas = cabecalho.size();
        exigir(linhas != null && !linhas.isEmpty() && linhas.size() <= 30, "A tabela deve ter de 1 a 30 linhas.");
        exigir(esperados != null, "O gabarito da tabela é obrigatório.");
        var gabarito = Map.copyOf(esperados);
        linhas = linhas.stream().map(List::copyOf).toList();
        var tipos = new HashMap<String, TipoCampo>();
        for (List<Celula> linha : linhas) {
            exigir(linha.size() == colunas, "Toda linha deve ter " + colunas + " células.");
            linha.stream().filter(c -> c.campo() != null).forEach(c ->
                exigir(tipos.put(c.campo(), c.tipo()) == null, "Campo repetido: " + c.campo() + "."));
        }
        exigir(!tipos.isEmpty(), "A tabela precisa de pelo menos um campo a preencher.");
        exigir(tipos.keySet().equals(gabarito.keySet()), "O gabarito deve ter exatamente um valor para cada campo.");
        tipos.forEach((campo, tipo) -> gabarito.get(campo).exigirTipo(tipo, campo));
        esperados = gabarito;
    }

    @Override
    public FormatoQuestao formato() {
        return FormatoQuestao.TABELA;
    }

    /** Cada campo na própria posição (D5), na ordem em que aparece na grade. */
    @Override
    public Correcao corrigir(Resposta resposta) {
        var campos = new LinkedHashMap<String, Boolean>();
        var gabarito = new LinkedHashMap<String, Object>();
        linhas.stream().flatMap(List::stream).map(Celula::campo).filter(c -> c != null).forEach(campo -> {
            ValorEsperado esperado = esperados.get(campo);
            campos.put(campo, esperado.confere(resposta.campos().get(campo)));
            gabarito.put(campo, esperado.exibir());
        });
        return new Correcao(campos, gabarito);
    }

    /** Número com tolerância absoluta (D3, padrão 0) ou lista de textos aceitos (D4). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ValorEsperado(BigDecimal valor, BigDecimal tolerancia, List<String> aceitas) {

        public ValorEsperado {
            exigir((valor == null) != (aceitas == null), "Informe um valor numérico ou as respostas aceitas.");
            if (valor != null) {
                tolerancia = tolerancia == null ? BigDecimal.ZERO : tolerancia;
                exigir(tolerancia.signum() >= 0, "A tolerância não pode ser negativa.");
            } else {
                exigir(tolerancia == null, "Tolerância só vale para campos numéricos.");
                aceitas = textos(aceitas, 1, 20, "Respostas aceitas");
            }
        }

        public static ValorEsperado numero(String valor, String tolerancia) {
            return new ValorEsperado(new BigDecimal(valor), tolerancia == null ? null : new BigDecimal(tolerancia), null);
        }

        public static ValorEsperado texto(String... aceitas) {
            return new ValorEsperado(null, null, List.of(aceitas));
        }

        boolean confere(String digitado) {
            if (valor != null) {
                return Validacao.numeroConfere(digitado, valor, tolerancia);
            }
            return digitado != null && aceitas.stream()
                .anyMatch(a -> Validacao.normalizar(a).equals(Validacao.normalizar(digitado)));
        }

        String exibir() {
            return valor != null ? valor.toPlainString() : aceitas.getFirst();
        }

        void exigirTipo(TipoCampo tipo, String campo) {
            exigir((tipo == TipoCampo.NUMERO) == (valor != null),
                "O gabarito do campo " + campo + " não combina com o tipo " + tipo + ".");
        }
    }
}
