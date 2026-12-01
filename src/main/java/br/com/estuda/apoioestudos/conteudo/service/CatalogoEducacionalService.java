package br.com.estuda.apoioestudos.conteudo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.conteudo.dto.AnoEscolarResponse;
import br.com.estuda.apoioestudos.conteudo.dto.AulaConteudoResponse;
import br.com.estuda.apoioestudos.conteudo.dto.AulaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.DisciplinaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.EtapaEnsinoResponse;
import br.com.estuda.apoioestudos.conteudo.dto.MaterialDidaticoResponse;
import br.com.estuda.apoioestudos.conteudo.entity.Aula;
import br.com.estuda.apoioestudos.conteudo.entity.EtapaEnsino;
import br.com.estuda.apoioestudos.conteudo.entity.MaterialDidatico;
import br.com.estuda.apoioestudos.conteudo.repository.AnoEscolarRepository;
import br.com.estuda.apoioestudos.conteudo.repository.AulaRepository;
import br.com.estuda.apoioestudos.conteudo.repository.DisciplinaRepository;
import br.com.estuda.apoioestudos.conteudo.repository.EtapaEnsinoRepository;

@Service
@Transactional(readOnly = true)
public class CatalogoEducacionalService {

    private final EtapaEnsinoRepository etapaEnsinoRepository;
    private final AnoEscolarRepository anoEscolarRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AulaRepository aulaRepository;

    public CatalogoEducacionalService(
        EtapaEnsinoRepository etapaEnsinoRepository,
        AnoEscolarRepository anoEscolarRepository,
        DisciplinaRepository disciplinaRepository,
        AulaRepository aulaRepository
    ) {
        this.etapaEnsinoRepository = etapaEnsinoRepository;
        this.anoEscolarRepository = anoEscolarRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.aulaRepository = aulaRepository;
    }

    public List<EtapaEnsinoResponse> listarEtapas() {
        return etapaEnsinoRepository.findAll().stream()
            .sorted(java.util.Comparator.comparingInt(EtapaEnsino::getOrdem))
            .map(etapa -> new EtapaEnsinoResponse(etapa.getId(), etapa.getNome(), etapa.getOrdem()))
            .toList();
    }

    public List<AnoEscolarResponse> listarAnos(Long etapaId) {
        garantirEtapaExiste(etapaId);
        return anoEscolarRepository.findByEtapaEnsinoIdOrderByOrdemAsc(etapaId).stream()
            .map(ano -> new AnoEscolarResponse(ano.getId(), ano.getNome(), ano.getOrdem(), etapaId))
            .toList();
    }

    public List<DisciplinaResponse> listarDisciplinas(Long anoId) {
        garantirAnoExiste(anoId);
        return disciplinaRepository.findByAnoEscolarIdOrderByOrdemAsc(anoId).stream()
            .map(disciplina -> new DisciplinaResponse(
                disciplina.getId(), disciplina.getNome(), disciplina.getDescricao(),
                disciplina.getOrdem(), anoId))
            .toList();
    }

    public List<AulaResponse> listarAulas(Long disciplinaId) {
        garantirDisciplinaExiste(disciplinaId);
        return aulaRepository.findByDisciplinaIdOrderByOrdemAsc(disciplinaId).stream()
            .map(aula -> new AulaResponse(
                aula.getId(), aula.getTitulo(), aula.getDescricao(), aula.getOrdem(), disciplinaId))
            .toList();
    }

    public AulaConteudoResponse consultarAula(Long aulaId) {
        Aula aula = aulaRepository.findById(aulaId)
            .orElseThrow(() -> new CatalogoNaoEncontradoException("Aula não encontrada."));

        List<MaterialDidaticoResponse> materiais = aula.getMateriais().stream()
            .map(this::paraMaterial)
            .toList();
        return new AulaConteudoResponse(
            aula.getId(), aula.getTitulo(), aula.getDescricao(), aula.getOrdem(),
            aula.getDisciplina().getId(), materiais);
    }

    private void garantirEtapaExiste(Long id) {
        if (!etapaEnsinoRepository.existsById(id)) {
            throw new CatalogoNaoEncontradoException("Etapa de ensino não encontrada.");
        }
    }

    private void garantirAnoExiste(Long id) {
        if (!anoEscolarRepository.existsById(id)) {
            throw new CatalogoNaoEncontradoException("Ano escolar não encontrado.");
        }
    }

    private void garantirDisciplinaExiste(Long id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new CatalogoNaoEncontradoException("Disciplina não encontrada.");
        }
    }

    private MaterialDidaticoResponse paraMaterial(MaterialDidatico material) {
        return new MaterialDidaticoResponse(
            material.getId(), material.getTipo(), material.getTitulo(), material.getConteudo(),
            material.getUrl(), material.getOrdem());
    }
}
