package br.com.estuda.apoioestudos.conteudo.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.conteudo.dto.AnoEscolarResponse;
import br.com.estuda.apoioestudos.conteudo.dto.AulaConteudoResponse;
import br.com.estuda.apoioestudos.conteudo.dto.AulaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.DisciplinaResponse;
import br.com.estuda.apoioestudos.conteudo.dto.EtapaEnsinoResponse;
import br.com.estuda.apoioestudos.conteudo.service.CatalogoEducacionalService;

/** Catálogo público: não existe na instância administrativa (#026). */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/catalogo")
public class CatalogoEducacionalController {

    private final CatalogoEducacionalService catalogoService;

    public CatalogoEducacionalController(CatalogoEducacionalService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/etapas")
    public List<EtapaEnsinoResponse> listarEtapas() {
        return catalogoService.listarEtapas();
    }

    @GetMapping("/etapas/{etapaId}/anos")
    public List<AnoEscolarResponse> listarAnos(@PathVariable Long etapaId) {
        return catalogoService.listarAnos(etapaId);
    }

    @GetMapping("/anos/{anoId}/disciplinas")
    public List<DisciplinaResponse> listarDisciplinas(@PathVariable Long anoId) {
        return catalogoService.listarDisciplinas(anoId);
    }

    @GetMapping("/disciplinas/{disciplinaId}/aulas")
    public List<AulaResponse> listarAulas(@PathVariable Long disciplinaId) {
        return catalogoService.listarAulas(disciplinaId);
    }

    @GetMapping("/aulas/{aulaId}")
    public AulaConteudoResponse consultarAula(@PathVariable Long aulaId) {
        return catalogoService.consultarAula(aulaId);
    }
}
