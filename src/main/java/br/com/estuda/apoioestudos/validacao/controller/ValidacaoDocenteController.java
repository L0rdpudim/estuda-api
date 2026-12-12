package br.com.estuda.apoioestudos.validacao.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import br.com.estuda.apoioestudos.validacao.dto.SolicitacaoValidacaoResponse;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;
import br.com.estuda.apoioestudos.validacao.service.SolicitacaoValidacaoService;

/**
 * Comprovação docente pelo professor ainda não validado (#014). Fica fora de /professores/**, que
 * exige o professor já validado. A análise acontece só na instância administrativa.
 */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/validacao-docente")
public class ValidacaoDocenteController {

    private final SolicitacaoValidacaoService service;

    public ValidacaoDocenteController(SolicitacaoValidacaoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoValidacaoResponse enviar(@AuthenticationPrincipal UsuarioAutenticado usuario,
        @RequestParam TipoDocumento tipoDocumento, @RequestPart List<MultipartFile> arquivos) {
        return service.enviar(usuario, tipoDocumento, arquivos);
    }

    @GetMapping
    public List<SolicitacaoValidacaoResponse> minhas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.minhas(usuario);
    }

    @PostMapping("/{id}/cancelamento")
    public SolicitacaoValidacaoResponse cancelar(@AuthenticationPrincipal UsuarioAutenticado usuario,
        @PathVariable Long id) {
        return service.cancelar(usuario, id);
    }
}
