package br.com.estuda.apoioestudos.atividade.service;

import static br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao.PUBLICADO;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.atividade.dto.DisciplinaEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.ProvaEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.repository.ProvaEnemRepository;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.conteudo.service.CatalogoEducacionalService;

/**
 * Seção do ENEM (#013, RN-023, RN-029 a RN-031): a prova de um ano, completa e na ordem dos números,
 * ou um sorteio entre as questões do ENEM de uma disciplina. Os dois filtros usam o mesmo banco de
 * questões. Só questões publicadas; o estudante responde dentro de uma tentativa ({@link TentativaService}).
 */
@Service
@Transactional(readOnly = true)
public class EnemService {

    /** Uma área do ENEM tem 45 questões. */
    static final int MAXIMO_SORTEIO = 45;
    static final int PADRAO_SORTEIO = 10;

    private final ProvaEnemRepository provas;
    private final QuestaoRepository questoes;
    private final CatalogoEducacionalService catalogo;

    public EnemService(ProvaEnemRepository provas, QuestaoRepository questoes, CatalogoEducacionalService catalogo) {
        this.provas = provas;
        this.questoes = questoes;
        this.catalogo = catalogo;
    }

    public List<ProvaEnemResponse> provas() {
        return provas.comQuestoes(PUBLICADO);
    }

    public List<DisciplinaEnemResponse> disciplinas() {
        return provas.disciplinasComQuestoes(PUBLICADO);
    }

    public List<QuestaoResponse> questoesDaProva(Long provaId, Long disciplinaId) {
        return daProva(provaId, disciplinaId).stream().map(QuestaoResponse::de).toList();
    }

    public List<QuestaoResponse> sortearDaDisciplina(Long disciplinaId, int quantidade) {
        return sortear(disciplinaId, quantidade).stream().map(QuestaoResponse::de).toList();
    }

    /** Prova completa, ou só as questões de uma disciplina dela (RN-029, RN-031). */
    List<Questao> daProva(Long provaId, Long disciplinaId) {
        if (!provas.existsById(provaId)) {
            throw new RecursoNaoEncontradoException("Prova do ENEM não encontrada.");
        }
        return questoes.daProvaEnem(provaId, disciplinaId, PUBLICADO);
    }

    /** Até {@code quantidade} questões distintas do ENEM da disciplina, de qualquer prova (RN-030). */
    List<Questao> sortear(Long disciplinaId, int quantidade) {
        if (quantidade < 1 || quantidade > MAXIMO_SORTEIO) {
            throw new IllegalArgumentException("A quantidade deve ser de 1 a " + MAXIMO_SORTEIO + ".");
        }
        catalogo.exigirDisciplina(disciplinaId);
        return questoes.sortearEnem(disciplinaId, quantidade);
    }
}
