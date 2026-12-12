package br.com.estuda.apoioestudos.administracao.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.estuda.apoioestudos.administracao.dto.RegistroAuditoriaResponse;
import br.com.estuda.apoioestudos.administracao.dto.TokenAdministrativoResponse;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.administracao.service.AutenticacaoAdministrativaService;
import br.com.estuda.apoioestudos.usuario.dto.LoginRequest;
import jakarta.validation.Valid;

/**
 * Rotas da equipe. Só existem com o perfil admin: na instância pública, /admin/** cai no
 * mesmo tratamento de qualquer rota inexistente (RN-036, CT-035).
 */
@RestController
@Profile("admin")
@RequestMapping("/admin/api/v1")
public class AdministracaoController {

    private final AutenticacaoAdministrativaService autenticacao;
    private final RegistroAuditoriaRepository auditoria;

    public AdministracaoController(
        AutenticacaoAdministrativaService autenticacao,
        RegistroAuditoriaRepository auditoria
    ) {
        this.autenticacao = autenticacao;
        this.auditoria = auditoria;
    }

    @PostMapping("/auth/login")
    public TokenAdministrativoResponse entrar(@Valid @RequestBody LoginRequest request) {
        return autenticacao.entrar(request);
    }

    /** Últimos 100 registros, do mais recente ao mais antigo. */
    @GetMapping("/auditoria")
    public List<RegistroAuditoriaResponse> auditoria() {
        return auditoria.findTop100ByOrderByIdDesc().stream().map(RegistroAuditoriaResponse::de).toList();
    }
}
