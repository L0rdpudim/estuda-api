package br.com.estuda.apoioestudos.atividade.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import br.com.estuda.apoioestudos.atividade.dto.QuestaoResponse;
import br.com.estuda.apoioestudos.atividade.dto.RespostaRequest;
import br.com.estuda.apoioestudos.atividade.dto.ResultadoVerificacaoResponse;
import br.com.estuda.apoioestudos.atividade.service.AtividadeService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/** Atividades: todas as rotas exigem login (RN-037); visitantes recebem 401 da cadeia de segurança. */
@RestController
@Profile("!admin")
@RequestMapping("/api/v1")
public class AtividadeController {

    private final AtividadeService atividades;

    public AtividadeController(AtividadeService atividades) {
        this.atividades = atividades;
    }

    @GetMapping("/aulas/{aulaId}/questoes")
    public List<QuestaoResponse> questoesDaAula(@PathVariable Long aulaId) {
        return atividades.questoesDaAula(aulaId);
    }

    @GetMapping("/disciplinas/{disciplinaId}/pratica")
    public List<QuestaoResponse> pratica(
        @PathVariable Long disciplinaId,
        @RequestParam(defaultValue = "10") int quantidade
    ) {
        return atividades.sortearPratica(disciplinaId, quantidade);
    }

    /** Verificação avulsa, só para professores (RN-039); estudantes usam /api/v1/tentativas. */
    @PostMapping("/questoes/{questaoId}/verificacao")
    public ResultadoVerificacaoResponse verificar(
        @AuthenticationPrincipal UsuarioAutenticado usuario,
        @PathVariable Long questaoId,
        @Valid @RequestBody RespostaRequest resposta
    ) {
        return atividades.verificar(usuario, questaoId, resposta.paraDominio());
    }
}
