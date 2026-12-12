package br.com.estuda.apoioestudos.atividade.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.atividade.dto.IniciarTentativaRequest;
import br.com.estuda.apoioestudos.atividade.dto.PaginaResponse;
import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoTentativaResponse;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoVerificacaoResponse;
import br.com.estuda.apoioestudos.atividade.dto.TentativaDetalheResponse;
import br.com.estuda.apoioestudos.atividade.dto.TentativaDetalheResponse.QuestaoDaTentativa;
import br.com.estuda.apoioestudos.atividade.dto.TentativaResponse;
import br.com.estuda.apoioestudos.atividade.dto.TentativaResumoResponse;
import br.com.estuda.apoioestudos.atividade.entity.Questao;
import br.com.estuda.apoioestudos.atividade.entity.RespostaTentativa;
import br.com.estuda.apoioestudos.atividade.entity.Tentativa;
import br.com.estuda.apoioestudos.atividade.entity.TipoAtividade;
import br.com.estuda.apoioestudos.atividade.formato.Correcao;
import br.com.estuda.apoioestudos.atividade.formato.Resposta;
import br.com.estuda.apoioestudos.atividade.repository.QuestaoRepository;
import br.com.estuda.apoioestudos.atividade.repository.RespostaTentativaRepository;
import br.com.estuda.apoioestudos.atividade.repository.TentativaRepository;
import br.com.estuda.apoioestudos.common.AcaoNaoPermitidaException;
import br.com.estuda.apoioestudos.common.ConflitoException;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import tools.jackson.databind.json.JsonMapper;

/**
 * Tentativas de estudantes (#011, RN-027, RN-034). Iniciar grava as questões apresentadas;
 * cada questão é verificada uma vez por tentativa (D7), com resposta e correção guardadas;
 * finalizar calcula o resultado. Professores não têm tentativas (RN-039).
 */
@Service
@Transactional
public class TentativaService {

    static final int POR_PAGINA = 20;

    private final AtividadeService atividades;
    private final EnemService enem;
    private final QuestaoRepository questoes;
    private final TentativaRepository tentativas;
    private final RespostaTentativaRepository respostas;
    private final JsonMapper json;

    public TentativaService(AtividadeService atividades, EnemService enem, QuestaoRepository questoes, TentativaRepository tentativas,
        RespostaTentativaRepository respostas, JsonMapper json) {
        this.atividades = atividades;
        this.enem = enem;
        this.questoes = questoes;
        this.tentativas = tentativas;
        this.respostas = respostas;
        this.json = json;
    }

    public TentativaResponse iniciar(UsuarioAutenticado usuario, IniciarTentativaRequest pedido) {
        exigirEstudante(usuario);
        List<Questao> apresentadas = switch (pedido.tipo()) {
            case AULA -> atividades.questoesPublicadasDaAula(exigir(pedido.aulaId(), "aulaId"));
            case PRATICA -> atividades.sortear(exigir(pedido.disciplinaId(), "disciplinaId"),
                Objects.requireNonNullElse(pedido.quantidade(), AtividadeService.PADRAO_PRATICA));
            case ENEM -> pedido.provaEnemId() != null
                ? enem.daProva(pedido.provaEnemId(), pedido.disciplinaId())
                : enem.sortear(exigir(pedido.disciplinaId(), "provaEnemId ou disciplinaId"),
                    Objects.requireNonNullElse(pedido.quantidade(), EnemService.PADRAO_SORTEIO));
        };
        if (apresentadas.isEmpty()) {
            throw new IllegalArgumentException("Não há questões disponíveis para esta atividade.");
        }
        // A prova completa do ENEM mistura disciplinas: guarda só o filtro pedido (RN-031, RN-032).
        boolean doEnem = pedido.tipo() == TipoAtividade.ENEM;
        Tentativa tentativa = tentativas.saveAndFlush(new Tentativa(usuario.id(), pedido.tipo(),
            pedido.tipo() == TipoAtividade.AULA ? pedido.aulaId() : null,
            doEnem ? pedido.disciplinaId() : apresentadas.getFirst().getDisciplina().getId(),
            doEnem ? pedido.provaEnemId() : null,
            apresentadas.stream().map(Questao::getId).toList()));
        return new TentativaResponse(tentativa.getId(), tentativa.getTipo(), tentativa.getIniciadaEm(),
            apresentadas.stream().map(QuestaoResponse::de).toList());
    }

    public ResultadoVerificacaoResponse verificar(UsuarioAutenticado usuario, Long tentativaId, Long questaoId,
        Resposta resposta) {
        Tentativa tentativa = aberta(usuario, tentativaId);
        if (!tentativa.apresentou(questaoId)) {
            throw new RecursoNaoEncontradoException("Questão não encontrada nesta tentativa.");
        }
        if (respostas.existsByTentativaIdAndQuestaoId(tentativaId, questaoId)) {
            throw new ConflitoException("Esta questão já foi verificada nesta tentativa.");
        }
        // A questão foi apresentada nesta tentativa: corrige mesmo que tenha sido despublicada depois.
        Questao questao = questoes.findById(questaoId).orElseThrow();
        Correcao correcao = questao.definicao().corrigir(resposta);
        respostas.save(new RespostaTentativa(tentativaId, questaoId, json.writeValueAsString(resposta),
            json.writeValueAsString(correcao), correcao.correta(), correcao.nota()));
        return ResultadoVerificacaoResponse.de(correcao, questao.getExplicacao());
    }

    public ResultadoTentativaResponse finalizar(UsuarioAutenticado usuario, Long tentativaId) {
        Tentativa tentativa = aberta(usuario, tentativaId);
        List<RespostaTentativa> verificadas = respostas.findByTentativaIdOrderByIdAsc(tentativaId);
        tentativa.finalizar(verificadas);
        return ResultadoTentativaResponse.de(tentativa, verificadas.size());
    }

    /** Histórico do próprio estudante (RN-003, RN-034), 20 por página, com filtros opcionais. */
    @Transactional(readOnly = true)
    public PaginaResponse<TentativaResumoResponse> historico(UsuarioAutenticado usuario, TipoAtividade tipo,
        Long disciplinaId, int pagina) {
        exigirEstudante(usuario);
        if (pagina < 0) {
            throw new IllegalArgumentException("A página deve ser maior ou igual a zero.");
        }
        return PaginaResponse.de(tentativas.historico(usuario.id(), tipo, disciplinaId, PageRequest.of(pagina, POR_PAGINA)));
    }

    /** Detalhe da tentativa: questões na ordem apresentada, com o gabarito só nas verificadas (D7, P8). */
    @Transactional(readOnly = true)
    public TentativaDetalheResponse detalhar(UsuarioAutenticado usuario, Long tentativaId) {
        exigirEstudante(usuario);
        Tentativa tentativa = tentativas.findByIdAndEstudanteId(tentativaId, usuario.id())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Tentativa não encontrada."));
        Map<Long, RespostaTentativa> verificadas = respostas.findByTentativaIdOrderByIdAsc(tentativaId).stream()
            .collect(Collectors.toMap(RespostaTentativa::getQuestaoId, Function.identity()));
        Map<Long, Questao> porId = questoes.findAllById(tentativa.getQuestoes()).stream()
            .collect(Collectors.toMap(Questao::getId, Function.identity()));
        return TentativaDetalheResponse.de(tentativa, tentativa.getQuestoes().stream()
            .map(id -> QuestaoDaTentativa.de(porId.get(id), verificadas.get(id))).toList());
    }

    /** Professores usam as atividades sem registro, então não têm tentativas, histórico nem progresso (RN-039). */
    static void exigirEstudante(UsuarioAutenticado usuario) {
        if (usuario.tipoPerfil() != TipoPerfil.ESTUDANTE) {
            throw new AcaoNaoPermitidaException("Professores usam as atividades sem registro de tentativas.");
        }
    }

    /** Só a tentativa do próprio estudante (a de outro responde 404) e ainda aberta (senão 409). */
    private Tentativa aberta(UsuarioAutenticado usuario, Long tentativaId) {
        Tentativa tentativa = tentativas.travarDoEstudante(tentativaId, usuario.id())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Tentativa não encontrada."));
        if (tentativa.isFinalizada()) {
            throw new ConflitoException("A tentativa já foi finalizada.");
        }
        return tentativa;
    }

    private static Long exigir(Long id, String campo) {
        if (id == null) {
            throw new IllegalArgumentException(campo + " é obrigatório para este tipo de atividade.");
        }
        return id;
    }
}
