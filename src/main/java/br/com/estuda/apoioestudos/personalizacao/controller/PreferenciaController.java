package br.com.estuda.apoioestudos.personalizacao.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasRequest;
import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasResponse;
import br.com.estuda.apoioestudos.personalizacao.service.PreferenciaService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import jakarta.validation.Valid;

/** Preferências do estudante autenticado (#017): visitantes recebem 401; professores, 403. */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/preferencias")
public class PreferenciaController {

    private final PreferenciaService preferencias;

    public PreferenciaController(PreferenciaService preferencias) {
        this.preferencias = preferencias;
    }

    @GetMapping
    public PreferenciasResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return preferencias.consultar(usuario);
    }

    @PutMapping
    public PreferenciasResponse responder(@AuthenticationPrincipal UsuarioAutenticado usuario,
        @Valid @RequestBody PreferenciasRequest pedido) {
        return preferencias.responder(usuario, pedido);
    }

    @PostMapping("/ignorar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ignorar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        preferencias.ignorar(usuario);
    }
}
