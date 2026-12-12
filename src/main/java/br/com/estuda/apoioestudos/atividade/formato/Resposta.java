package br.com.estuda.apoioestudos.atividade.formato;

import java.util.List;
import java.util.Map;

/**
 * O que o estudante enviou, sem tratamento (o backend normaliza na correção, D3/D4).
 * Cada formato lê só o que lhe interessa; o que faltar conta como campo vazio, isto é, errado (D6).
 */
public record Resposta(String alternativa, Boolean resposta, Map<String, String> campos, List<Integer> opcoesMarcadas) {

    public Resposta {
        campos = campos == null ? Map.of() : campos;
        opcoesMarcadas = opcoesMarcadas == null ? List.of() : opcoesMarcadas;
    }
}
