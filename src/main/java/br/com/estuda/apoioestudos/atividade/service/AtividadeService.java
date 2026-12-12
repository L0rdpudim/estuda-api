package br.com.estuda.apoioestudos.atividade.service;

import static br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao.PUBLICADO;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoVerificacaoResponse;
import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.entity.UsoQuestao;
import br.com.estuda.apoioestudos.atividade.formato.Resposta;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.conteudo.service.CatalogoEducacionalService;

/**
 * Disponibiliza questões e corrige respostas (#010, RN-022 a RN-026). Só conteúdo publicado:
 * rascunho responde 404, como no catálogo. Ainda não grava nada: tentativas são da #011.
 */
@Service
@Transactional(readOnly = true)
public class AtividadeService {

    static final int MAXIMO_PRATICA = 20;

    private final QuestaoRepository questoes;
    private final CatalogoEducacionalService catalogo;

    public AtividadeService(QuestaoRepository questoes, CatalogoEducacionalService catalogo) {
        this.questoes = questoes;
        this.catalogo = catalogo;
    }

    /** Questões fixas da aula, sempre as mesmas e na mesma ordem (RN-022). */
    public List<QuestaoResponse> questoesDaAula(Long aulaId) {
        catalogo.exigirAulaPublicada(aulaId);
        return questoes.findByAulaIdAndSituacaoOrderByOrdemAsc(aulaId, PUBLICADO).stream()
            .map(QuestaoResponse::de).toList();
    }

    /** Sorteia até {@code quantidade} questões distintas; com banco menor, devolve todas embaralhadas. */
    public List<QuestaoResponse> sortearPratica(Long disciplinaId, int quantidade) {
        if (quantidade < 1 || quantidade > MAXIMO_PRATICA) {
            throw new IllegalArgumentException("A quantidade deve ser de 1 a " + MAXIMO_PRATICA + ".");
        }
        catalogo.exigirDisciplina(disciplinaId);
        return questoes.sortearPratica(disciplinaId, quantidade).stream().map(QuestaoResponse::de).toList();
    }

    /** Correção sob solicitação, calculada aqui a partir do gabarito (RN-025, RN-026). */
    public ResultadoVerificacaoResponse verificar(Long questaoId, Resposta resposta) {
        Questao questao = questoes.findByIdAndSituacao(questaoId, PUBLICADO)
            .filter(q -> q.getUso() != UsoQuestao.AULA || q.getAula().getSituacao() == PUBLICADO)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Questão não encontrada."));
        return ResultadoVerificacaoResponse.de(questao.definicao().corrigir(resposta), questao.getExplicacao());
    }
}
