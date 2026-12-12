package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Indicadores do ENEM, separados das aulas e da prática (RN-032, P7). Seguem as mesmas fórmulas:
 * na taxa de acerto, de cada prova (com o mesmo filtro) conta só a primeira tentativa; os sorteios
 * por disciplina contam todos.
 */
public record ProgressoEnemResponse(int atividadesRealizadas, BigDecimal taxaDeAcerto, List<Prova> provas,
    List<Disciplina> disciplinas) {

    /** Resultados da prova completa (sem filtro de disciplina), como os de uma aula (P5). */
    public record Prova(Long id, short ano, String nome, String situacao, BigDecimal primeiroResultado,
        BigDecimal melhorResultado, BigDecimal ultimoResultado, int tentativas) {
    }

    /** Taxa de acerto por disciplina, contando cada questão pela disciplina dela (a prova mistura disciplinas). */
    public record Disciplina(Long id, String nome, long questoes, BigDecimal taxaDeAcerto) {
    }
}
