package br.com.estuda.apoioestudos.atividade.formato;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.regex.Pattern;

/** Validações comuns dos formatos; todas lançam {@link IllegalArgumentException}. */
final class Validacao {

    private static final Pattern ID_CAMPO = Pattern.compile("[a-z][a-z0-9_]{0,29}");
    private static final Pattern ACENTOS = Pattern.compile("\\p{M}+");
    private static final Pattern NUMERO = Pattern.compile("[+-]?(\\d+([.,]\\d*)?|[.,]\\d+)");
    private static final Pattern ESPACOS = Pattern.compile("\\s+");

    private Validacao() {
    }

    static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    static String texto(String valor, String nome) {
        exigir(valor != null && !valor.isBlank(), nome + " é obrigatório.");
        return valor.trim();
    }

    static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    static BigDecimal numero(BigDecimal valor, String nome) {
        exigir(valor != null, nome + " é obrigatório.");
        return valor;
    }

    /** Lista de textos sem vazios nem repetidos (comparação como na correção, D4). */
    static List<String> textos(List<String> valores, int minimo, int maximo, String nome) {
        exigir(
            valores != null && valores.size() >= minimo && valores.size() <= maximo,
            nome + ": informe de " + minimo + " a " + maximo + " itens."
        );
        var normalizados = new HashSet<String>();
        var limpos = valores.stream().map(v -> texto(v, "Cada item de " + nome)).toList();
        limpos.forEach(v -> exigir(normalizados.add(normalizar(v)), nome + ": itens repetidos."));
        return limpos;
    }

    static String idCampo(String id) {
        exigir(id != null && ID_CAMPO.matcher(id).matches(),
            "Identificador de campo inválido: use letras minúsculas, números e _ (até 30).");
        return id;
    }

    /** Número digitado com vírgula ou ponto decimal, ignorando espaços (D3); vazio se não for número. */
    static Optional<BigDecimal> lerNumero(String digitado) {
        String limpo = digitado == null ? "" : ESPACOS.matcher(digitado).replaceAll("");
        return NUMERO.matcher(limpo).matches()
            ? Optional.of(new BigDecimal(limpo.replace(',', '.')))
            : Optional.empty();
    }

    /** Certo se a distância até o esperado não passa da tolerância (D3). */
    static boolean numeroConfere(String digitado, BigDecimal esperado, BigDecimal tolerancia) {
        return lerNumero(digitado).map(n -> n.subtract(esperado).abs().compareTo(tolerancia) <= 0).orElse(false);
    }

    /** Ignora maiúsculas e minúsculas, acentos e espaços extras (D4). */
    static String normalizar(String texto) {
        String semAcentos = ACENTOS.matcher(Normalizer.normalize(texto, Normalizer.Form.NFD)).replaceAll("");
        return ESPACOS.matcher(semAcentos.strip()).replaceAll(" ").toLowerCase(Locale.ROOT);
    }
}
