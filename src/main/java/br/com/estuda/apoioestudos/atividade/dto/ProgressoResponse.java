package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Indicadores do estudante (RN-033, RN-035; nota "Progresso e indicadores"). Notas, taxas e
 * progresso vão de 0 a 1, com duas casas; taxa nula quando ainda não há questão respondida.
 */
public record ProgressoResponse(int disciplinasEstudadas, BigDecimal taxaDeAcerto, int atividadesRealizadas,
    List<Disciplina> disciplinas) {

    /** Progresso (P3) e taxas de acerto (P4) de uma disciplina. */
    public record Disciplina(Long id, String nome, int aulasConcluidas, int aulasComQuestoes, BigDecimal progresso,
        BigDecimal taxaDeAcerto, BigDecimal taxaDeAcertoAulas, BigDecimal taxaDeAcertoPratica,
        int atividadesRealizadas, Instant ultimaAtividade) {
    }

    /** Situação e resultados de uma aula (P1, P5). */
    public record Aula(Long id, String titulo, int ordem, String situacao, BigDecimal primeiroResultado,
        BigDecimal melhorResultado, BigDecimal ultimoResultado, int tentativas) {
    }

    /** Resposta de /progresso/disciplinas/{id}: a disciplina e cada aula publicada com questões. */
    public record DaDisciplina(Disciplina disciplina, List<Aula> aulas) {
    }
}
