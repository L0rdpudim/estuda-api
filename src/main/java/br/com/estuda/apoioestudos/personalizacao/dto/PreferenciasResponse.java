package br.com.estuda.apoioestudos.personalizacao.dto;

import java.time.Instant;
import java.util.List;

import br.com.estuda.apoioestudos.personalizacao.entity.Metodologia;
import br.com.estuda.apoioestudos.personalizacao.entity.SituacaoQuestionario;

/** Preferências do estudante; PENDENTE quando ainda não respondeu nem ignorou (o site pergunta). */
public record PreferenciasResponse(
    SituacaoQuestionario situacao,
    Ano anoEscolar,
    List<Disciplina> disciplinas,
    List<Metodologia> metodologias,
    Boolean interesseEnem,
    Instant atualizadaEm
) {
    public record Ano(Long id, String nome, Long etapaId, String etapa) {
    }

    public record Disciplina(Long id, String nome) {
    }

    public static PreferenciasResponse pendente() {
        return new PreferenciasResponse(SituacaoQuestionario.PENDENTE, null, List.of(), List.of(), null, null);
    }
}
