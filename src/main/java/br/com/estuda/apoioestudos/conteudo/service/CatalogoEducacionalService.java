package br.com.estuda.apoioestudos.conteudo.service;

import static br.com.estuda.apoioestudos.conteudo.entity.SituacaoPublicacao.PUBLICADO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.conteudo.dto.AnoEscolarResponse;
import br.com.estuda.apoioestudos.conteudo.entity.Disciplina;
import br.com.estuda.apoioestudos.conteudo.dto.AulaConteudoResponse;
import br.com.estuda.apoioestudos.conteudo.dto.AulaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.DisciplinaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.EtapaEnsinoResponse;
import br.com.estuda.apoioestudos.conteudo.dto.MaterialDidaticoResponse;
import br.com.estuda.apoioestudos.conteudo.repository.AnoEscolarRepository;
import br.com.estuda.apoioestudos.conteudo.repository.AulaRepository;
import br.com.estuda.apoioestudos.conteudo.repository.DisciplinaRepository;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;

@Service
@Transactional(readOnly = true)
public class CatalogoEducacionalService {

    private final EtapaEnsinoRepository etapas;
    private final AnoEscolarRepository anos;
    private final DisciplinaRepository disciplinas;
    private final AulaRepository aulas;

    public CatalogoEducacionalService(
        EtapaEnsinoRepository etapas,
        AnoEscolarRepository anos,
        DisciplinaRepository disciplinas,
        AulaRepository aulas
    ) {
        this.etapas = etapas;
        this.anos = anos;
        this.disciplinas = disciplinas;
        this.aulas = aulas;
    }

    public List<EtapaEnsinoResponse> listarEtapas() {
        return etapas.findAllByOrderByOrdemAsc().stream()
            .map(e -> new EtapaEnsinoResponse(e.getId(), e.getNome(), e.getOrdem()))
            .toList();
    }

    public List<AnoEscolarResponse> listarAnos(Long etapaId) {
        return exigirPai(anos.findByEtapaEnsinoIdOrderByOrdemAsc(etapaId).stream()
            .map(a -> new AnoEscolarResponse(a.getId(), a.getNome(), a.getOrdem(), etapaId))
            .toList(), etapas, etapaId, "Etapa de ensino não encontrada.");
    }

    public List<DisciplinaResponse> listarDisciplinas(Long anoId) {
        return exigirPai(disciplinas.findByAnoEscolarIdOrderByOrdemAsc(anoId).stream()
            .map(d -> new DisciplinaResponse(d.getId(), d.getNome(), d.getDescricao(), d.getOrdem(), anoId))
            .toList(), anos, anoId, "Ano escolar não encontrado.");
    }

    public List<AulaResponse> listarAulas(Long disciplinaId) {
        return exigirPai(aulas.findByDisciplinaIdAndSituacaoOrderByOrdemAsc(disciplinaId, PUBLICADO)
            .stream()
            .map(a -> new AulaResponse(
                a.getId(), a.getChave(), a.getTitulo(), a.getDescricao(), a.getOrdem(), disciplinaId))
            .toList(), disciplinas, disciplinaId, "Disciplina não encontrada.");
    }

    /** Rascunhos respondem 404, sem revelar que a aula existe (RN-037). */
    public AulaConteudoResponse consultarAula(Long aulaId) {
        var aula = aulas.findWithMateriaisByIdAndSituacao(aulaId, PUBLICADO)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Aula não encontrada."));
        return new AulaConteudoResponse(
            aula.getId(), aula.getChave(), aula.getTitulo(), aula.getDescricao(), aula.getOrdem(),
            aula.getDisciplina().getId(),
            aula.getMateriais().stream()
                .map(m -> new MaterialDidaticoResponse(
                    m.getId(), m.getTipo(), m.getTitulo(), m.getConteudo(), m.getUrl(), m.getOrdem()))
                .toList());
    }

    /** Para outros módulos (atividades): 404 se a aula não existir ou não estiver publicada. */
    public void exigirAulaPublicada(Long aulaId) {
        if (!aulas.existsByIdAndSituacao(aulaId, PUBLICADO)) {
            throw new RecursoNaoEncontradoException("Aula não encontrada.");
        }
    }

    /** Para outros módulos: nome de cada disciplina existente entre as pedidas. */
    public Map<Long, String> nomesDasDisciplinas(Collection<Long> ids) {
        return disciplinas.findAllById(ids).stream().collect(Collectors.toMap(Disciplina::getId, Disciplina::getNome));
    }

    public void exigirDisciplina(Long disciplinaId) {
        if (!disciplinas.existsById(disciplinaId)) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada.");
        }
    }

    /**
     * Lista vazia é ambígua: o pai pode não existir (404) ou não ter filhos (200).
     * A verificação extra só acontece nesse caso, poupando uma consulta no caminho comum.
     */
    private static <T> List<T> exigirPai(
        List<T> filhos, JpaRepository<?, Long> pais, Long paiId, String mensagem
    ) {
        if (filhos.isEmpty() && !pais.existsById(paiId)) {
            throw new RecursoNaoEncontradoException(mensagem);
        }
        return filhos;
    }
}
