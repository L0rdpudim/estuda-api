package br.com.estuda.apoioestudos.atividade.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonRawValue;

import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.entity.RespostaTentativa;
import br.com.estuda.apoioestudos.atividade.entity.Tentativa;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;
import br.com.estuda.apoioestudos.atividade.formato.FormatoQuestao;

/** Tentativa com cada questão na ordem apresentada, a resposta enviada e a correção do momento. */
public record TentativaDetalheResponse(Long id, TipoAtividade tipo, String situacao, Long aulaId, Long disciplinaId,
    Long provaEnemId, Instant iniciadaEm, Instant finalizadaEm, Integer acertos, Integer total, BigDecimal nota,
    List<QuestaoDaTentativa> questoes) {

    /**
     * Questão verificada traz resposta, correção (com o gabarito) e explicação (D7). Não verificada
     * vem só com o enunciado, mesmo depois de finalizar: nunca mostra o gabarito (P8).
     */
    public record QuestaoDaTentativa(Long id, FormatoQuestao formato, String enunciado, @JsonRawValue String estrutura,
        boolean verificada, @JsonRawValue String resposta, @JsonRawValue String correcao, String explicacao) {

        public static QuestaoDaTentativa de(Questao questao, RespostaTentativa verificada) {
            return verificada == null
                ? new QuestaoDaTentativa(questao.getId(), questao.getFormato(), questao.getEnunciado(),
                    questao.getEstrutura(), false, null, null, null)
                : new QuestaoDaTentativa(questao.getId(), questao.getFormato(), questao.getEnunciado(),
                    questao.getEstrutura(), true, verificada.getResposta(), verificada.getCorrecao(),
                    questao.getExplicacao());
        }
    }

    public static TentativaDetalheResponse de(Tentativa t, List<QuestaoDaTentativa> questoes) {
        return new TentativaDetalheResponse(t.getId(), t.getTipo(), TentativaResumoResponse.situacao(t.getFinalizadaEm()),
            t.getAulaId(), t.getDisciplinaId(), t.getProvaEnemId(), t.getIniciadaEm(), t.getFinalizadaEm(),
            t.getAcertos(), t.getTotal(), t.getNota(), questoes);
    }
}
