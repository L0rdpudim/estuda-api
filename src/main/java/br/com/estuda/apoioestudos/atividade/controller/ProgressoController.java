package br.com.estuda.apoioestudos.atividade.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.atividade.dto.ProgressoEnemResponse;
import br.com.estuda.apoioestudos.atividade.dto.ProgressoResponse;
import br.com.estuda.apoioestudos.atividade.service.ProgressoService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/** Progresso do estudante autenticado (RN-033, RN-035): visitantes recebem 401; professores, 403. */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/progresso")
public class ProgressoController {

    private final ProgressoService progresso;

    public ProgressoController(ProgressoService progresso) {
        this.progresso = progresso;
    }

    @GetMapping
    public ProgressoResponse geral(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return progresso.geral(usuario);
    }

    @GetMapping("/disciplinas/{disciplinaId}")
    public ProgressoResponse.DaDisciplina daDisciplina(@AuthenticationPrincipal UsuarioAutenticado usuario,
        @PathVariable Long disciplinaId) {
        return progresso.daDisciplina(usuario, disciplinaId);
    }

    @GetMapping("/enem")
    public ProgressoEnemResponse enem(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return progresso.enem(usuario);
    }
}
