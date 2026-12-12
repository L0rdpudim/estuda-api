package br.com.estuda.apoioestudos.atividade.service;

import static br.com.estuda.apoioestudos.atividade.entity.TipoAtividade.AULA;
import static br.com.estuda.apoioestudos.atividade.entity.TipoAtividade.ENEM;
import static br.com.estuda.apoioestudos.atividade.entity.TipoAtividade.PRATICA;
import static br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao.PUBLICADO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.atividade.dto.ProgressoEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.ProgressoResponse;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;
import br.com.estuda.apoioestudos.atividade.repository.AulaComQuestoes;
import br.com.estuda.apoioestudos.atividade.repository.DesempenhoTentativa;
import br.com.estuda.apoioestudos.atividade.repository.ProvaEnemRepository;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.atividade.repository.TentativaRepository;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.conteudo.service.CatalogoEducacionalService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/**
 * Indicadores de progresso (#012, RN-035, nota "Progresso e indicadores", P1 a P9). Calculados na
 * hora a partir das tentativas, que são imutáveis (P9). Só contam as finalizadas (P6), e o ENEM tem
 * indicadores próprios (P7). Progresso é avanço no conteúdo; taxa de acerto é desempenho: não se misturam.
 */
@Service
@Transactional(readOnly = true)
public class ProgressoService {

    /** A primeira tentativa é a que começou antes; o ID desempata. */
    private static final Comparator<DesempenhoTentativa> ORDEM =
        Comparator.comparing(DesempenhoTentativa::iniciadaEm).thenComparing(DesempenhoTentativa::id);

    private final TentativaRepository tentativas;
    private final QuestaoRepository questoes;
    private final ProvaEnemRepository provas;
    private final CatalogoEducacionalService catalogo;

    /** Aula e prática formam o bloco das disciplinas; o ENEM, o seu (P7). */
    private static final List<TipoAtividade> AULA_E_PRATICA = List.of(AULA, PRATICA);

    public ProgressoService(TentativaRepository tentativas, QuestaoRepository questoes, ProvaEnemRepository provas,
        CatalogoEducacionalService catalogo) {
        this.tentativas = tentativas;
        this.questoes = questoes;
        this.provas = provas;
        this.catalogo = catalogo;
    }

    /** Visão geral: cada disciplina estudada, da atividade mais recente para a mais antiga. */
    public ProgressoResponse geral(UsuarioAutenticado usuario) {
        TentativaService.exigirEstudante(usuario);
        var finalizadas = finalizadas(tentativas.desempenho(usuario.id(), null, AULA_E_PRATICA));
        var porDisciplina = finalizadas.stream().collect(Collectors.groupingBy(DesempenhoTentativa::disciplinaId));
        var nomes = catalogo.nomesDasDisciplinas(porDisciplina.keySet());
        var aulas = aulasComQuestoes(porDisciplina.keySet());
        var disciplinas = porDisciplina.entrySet().stream()
            .map(e -> indicadores(e.getKey(), nomes.get(e.getKey()), e.getValue(), aulas.getOrDefault(e.getKey(), List.of())))
            .sorted(Comparator.comparing(ProgressoResponse.Disciplina::ultimaAtividade).reversed())
            .toList();
        return new ProgressoResponse(disciplinas.size(), taxa(doAprendizado(finalizadas)), finalizadas.size(), disciplinas);
    }

    /** Uma disciplina e cada aula publicada com questões, mesmo as ainda não iniciadas. */
    public ProgressoResponse.DaDisciplina daDisciplina(UsuarioAutenticado usuario, Long disciplinaId) {
        TentativaService.exigirEstudante(usuario);
        String nome = catalogo.nomesDasDisciplinas(List.of(disciplinaId)).get(disciplinaId);
        if (nome == null) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada.");
        }
        var todas = tentativas.desempenho(usuario.id(), disciplinaId, AULA_E_PRATICA);
        var aulas = questoes.aulasComQuestoes(List.of(disciplinaId), PUBLICADO);
        var porAula = todas.stream().filter(t -> t.tipo() == AULA)
            .collect(Collectors.groupingBy(DesempenhoTentativa::aulaId));
        return new ProgressoResponse.DaDisciplina(indicadores(disciplinaId, nome, finalizadas(todas), aulas),
            aulas.stream().map(a -> aula(a, porAula.getOrDefault(a.id(), List.of()))).toList());
    }

    /** ENEM (RN-032, P7): cada prova com questões publicadas e a taxa de acerto por disciplina. */
    public ProgressoEnemResponse enem(UsuarioAutenticado usuario) {
        TentativaService.exigirEstudante(usuario);
        var todas = tentativas.desempenho(usuario.id(), null, List.of(ENEM));
        var finalizadas = finalizadas(todas);
        var aprendizado = doAprendizado(finalizadas);
        var completas = todas.stream().filter(t -> t.provaEnemId() != null && t.disciplinaId() == null)
            .collect(Collectors.groupingBy(DesempenhoTentativa::provaEnemId));
        var porProva = provas.comQuestoes(PUBLICADO).stream().map(p -> {
            var r = resultados(completas.getOrDefault(p.id(), List.of()));
            return new ProgressoEnemResponse.Prova(p.id(), p.ano(), p.nome(), r.situacao(), r.primeiro(), r.melhor(),
                r.ultimo(), r.tentativas());
        }).toList();
        var porDisciplina = aprendizado.isEmpty() ? List.<ProgressoEnemResponse.Disciplina>of()
            : tentativas.porDisciplina(aprendizado.stream().map(DesempenhoTentativa::id).toList()).stream()
                .map(d -> new ProgressoEnemResponse.Disciplina(d.getId(), d.getNome(), d.getQuestoes(),
                    taxa(d.getSoma(), d.getQuestoes())))
                .toList();
        return new ProgressoEnemResponse(finalizadas.size(), taxa(aprendizado), porProva, porDisciplina);
    }

    private Map<Long, List<AulaComQuestoes>> aulasComQuestoes(Collection<Long> disciplinas) {
        return disciplinas.isEmpty() ? Map.of() : questoes.aulasComQuestoes(disciplinas, PUBLICADO).stream()
            .collect(Collectors.groupingBy(AulaComQuestoes::disciplinaId));
    }

    private static ProgressoResponse.Disciplina indicadores(Long id, String nome, List<DesempenhoTentativa> finalizadas,
        List<AulaComQuestoes> aulas) {
        Set<Long> feitas = finalizadas.stream().filter(t -> t.tipo() == AULA)
            .map(DesempenhoTentativa::aulaId).collect(Collectors.toSet());
        int concluidas = (int) aulas.stream().filter(a -> feitas.contains(a.id())).count();
        var aprendizado = doAprendizado(finalizadas);
        return new ProgressoResponse.Disciplina(id, nome, concluidas, aulas.size(), progresso(concluidas, aulas.size()),
            taxa(aprendizado), taxa(doTipo(aprendizado, AULA)), taxa(doTipo(aprendizado, PRATICA)), finalizadas.size(),
            finalizadas.stream().map(DesempenhoTentativa::finalizadaEm).max(Comparator.naturalOrder()).orElse(null));
    }

    private static ProgressoResponse.Aula aula(AulaComQuestoes aula, List<DesempenhoTentativa> daAula) {
        var r = resultados(daAula);
        return new ProgressoResponse.Aula(aula.id(), aula.titulo(), aula.ordem(), r.situacao(), r.primeiro(), r.melhor(),
            r.ultimo(), r.tentativas());
    }

    private record Resultados(String situacao, BigDecimal primeiro, BigDecimal melhor, BigDecimal ultimo, int tentativas) {
    }

    /** P1 e P5 (aula ou prova): concluída com qualquer tentativa finalizada; primeiro, melhor e último resultado. */
    private static Resultados resultados(List<DesempenhoTentativa> daAtividade) {
        var finalizadas = finalizadas(daAtividade).stream().sorted(ORDEM).toList();
        if (finalizadas.isEmpty()) {
            return new Resultados(daAtividade.isEmpty() ? "NAO_INICIADA" : "EM_ANDAMENTO", null, null, null, 0);
        }
        return new Resultados("CONCLUIDA", finalizadas.getFirst().nota(),
            finalizadas.stream().map(DesempenhoTentativa::nota).max(Comparator.naturalOrder()).orElseThrow(),
            finalizadas.stream().max(Comparator.comparing(DesempenhoTentativa::finalizadaEm)).orElseThrow().nota(),
            finalizadas.size());
    }

    /**
     * P4: o que mede o aprendizado é a primeira tentativa das atividades de questões fixas (aula ou
     * prova do ENEM, em que o gabarito aparece depois da verificação) e todas as de questões sorteadas.
     */
    private static List<DesempenhoTentativa> doAprendizado(List<DesempenhoTentativa> finalizadas) {
        BinaryOperator<DesempenhoTentativa> primeira = BinaryOperator.minBy(ORDEM);
        var primeiras = finalizadas.stream().filter(DesempenhoTentativa::questoesFixas)
            .collect(Collectors.toMap(DesempenhoTentativa::atividade, t -> t, primeira)).values();
        return Stream.concat(primeiras.stream(), finalizadas.stream().filter(t -> !t.questoesFixas())).toList();
    }

    /** Soma das notas das questões ÷ número de questões; as não verificadas valem 0 (D6). */
    private static BigDecimal taxa(List<DesempenhoTentativa> consideradas) {
        return taxa(consideradas.stream().map(DesempenhoTentativa::somaNotas).reduce(BigDecimal.ZERO, BigDecimal::add),
            consideradas.stream().mapToInt(DesempenhoTentativa::total).sum());
    }

    private static BigDecimal taxa(BigDecimal somaNotas, long questoes) {
        return questoes == 0 ? null : somaNotas.divide(BigDecimal.valueOf(questoes), 2, RoundingMode.HALF_UP);
    }

    /** Arredonda para baixo: 1,00 (100%) só com todas as aulas concluídas. */
    private static BigDecimal progresso(int concluidas, int aulas) {
        return aulas == 0 ? null : BigDecimal.valueOf(concluidas).divide(BigDecimal.valueOf(aulas), 2, RoundingMode.DOWN);
    }

    private static List<DesempenhoTentativa> finalizadas(List<DesempenhoTentativa> tentativas) {
        return tentativas.stream().filter(DesempenhoTentativa::finalizada).toList();
    }

    private static List<DesempenhoTentativa> doTipo(List<DesempenhoTentativa> tentativas, TipoAtividade tipo) {
        return tentativas.stream().filter(t -> t.tipo() == tipo).toList();
    }
}
