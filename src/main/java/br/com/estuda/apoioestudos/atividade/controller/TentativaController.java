package br.com.estuda.apoioestudos.atividade.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import br.com.estuda.apoioestudos.atividade.dto.IniciarTentativaRequest;
import br.com.estuda.apoioestudos.atividade.dto.RespostaRequest;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoTentativaResponse;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoVerificacaoResponse;
import br.com.estuda.apoioestudos.atividade.dto.TentativaResponse;
import br.com.estuda.apoioestudos.atividade.service.TentativaService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/** Tentativas do estudante autenticado (RN-027, RN-037): visitantes recebem 401. */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1/tentativas")
public class TentativaController {

    private final TentativaService tentativas;

    public TentativaController(TentativaService tentativas) {
        this.tentativas = tentativas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TentativaResponse iniciar(
        @AuthenticationPrincipal UsuarioAutenticado usuario,
        @Valid @RequestBody IniciarTentativaRequest pedido
    ) {
        return tentativas.iniciar(usuario, pedido);
    }

    @PostMapping("/{tentativaId}/questoes/{questaoId}/verificacao")
    public ResultadoVerificacaoResponse verificar(
        @AuthenticationPrincipal UsuarioAutenticado usuario,
        @PathVariable Long tentativaId,
        @PathVariable Long questaoId,
        @Valid @RequestBody RespostaRequest resposta
    ) {
        return tentativas.verificar(usuario, tentativaId, questaoId, resposta.paraDominio());
    }

    @PostMapping("/{tentativaId}/finalizacao")
    public ResultadoTentativaResponse finalizar(
        @AuthenticationPrincipal UsuarioAutenticado usuario,
        @PathVariable Long tentativaId
    ) {
        return tentativas.finalizar(usuario, tentativaId);
    }
}
