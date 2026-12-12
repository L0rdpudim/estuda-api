package br.com.estuda.apoioestudos.conteudo.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<EtapaEnsinoResponse>> listarEtapas() {
        return ResponseEntity.ok(catalogoService.listarEtapas());
    }

    @GetMapping("/etapas/{etapaId}/anos")
    public ResponseEntity<List<AnoEscolarResponse>> listarAnos(@PathVariable Long etapaId) {
        return ResponseEntity.ok(catalogoService.listarAnos(etapaId));
    }

    @GetMapping("/anos/{anoId}/disciplinas")
    public ResponseEntity<List<DisciplinaResponse>> listarDisciplinas(@PathVariable Long anoId) {
        return ResponseEntity.ok(catalogoService.listarDisciplinas(anoId));
    }

    @GetMapping("/disciplinas/{disciplinaId}/aulas")
    public ResponseEntity<List<AulaResponse>> listarAulas(@PathVariable Long disciplinaId) {
        return ResponseEntity.ok(catalogoService.listarAulas(disciplinaId));
    }

    @GetMapping("/aulas/{aulaId}")
    public ResponseEntity<AulaConteudoResponse> consultarAula(@PathVariable Long aulaId) {
        return ResponseEntity.ok(catalogoService.consultarAula(aulaId));
    }
}
