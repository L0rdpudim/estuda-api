package br.com.estuda.apoioestudos.validacao.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import br.com.estuda.apoioestudos.validacao.dto.RecusaRequest;
import br.com.estuda.apoioestudos.validacao.dto.SolicitacaoAnaliseResponse;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.service.AnaliseValidacaoService;
import jakarta.validation.Valid;

/** Análise da validação docente pela equipe (RN-014). Só existe na instância administrativa. */
@RestController
@Profile("admin")
@RequestMapping("/admin/api/v1/validacoes")
public class AnaliseValidacaoController {

    private final AnaliseValidacaoService service;

    public AnaliseValidacaoController(AnaliseValidacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<SolicitacaoAnaliseResponse> listar(
        @RequestParam(defaultValue = "PENDENTE") SituacaoSolicitacao situacao) {
        return service.listar(situacao);
    }

    @GetMapping("/{id}")
    public SolicitacaoAnaliseResponse detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    /** Sempre como anexo e sem cache: o documento não fica guardado no navegador nem em proxies (RN-015). */
    @GetMapping("/{id}/documentos/{documentoId}")
    public ResponseEntity<byte[]> abrir(@AuthenticationPrincipal UsuarioAutenticado equipe, @PathVariable Long id,
        @PathVariable Long documentoId) {
        var arquivo = service.abrir(equipe.id(), id, documentoId);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(arquivo.tipoConteudo()))
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename("documento-" + documentoId).build().toString())
            .header("X-Content-Type-Options", "nosniff")
            .body(arquivo.conteudo());
    }

    @PostMapping("/{id}/aprovacao")
    public SolicitacaoAnaliseResponse aprovar(@AuthenticationPrincipal UsuarioAutenticado equipe,
        @PathVariable Long id) {
        return service.aprovar(equipe.id(), id);
    }

    @PostMapping("/{id}/recusa")
    public SolicitacaoAnaliseResponse recusar(@AuthenticationPrincipal UsuarioAutenticado equipe,
        @PathVariable Long id, @Valid @RequestBody RecusaRequest recusa) {
        return service.recusar(equipe.id(), id, recusa);
    }
}
