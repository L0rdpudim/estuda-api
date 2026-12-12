package br.com.estuda.apoioestudos.administracao.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import br.com.estuda.apoioestudos.administracao.dto.TokenAdministrativoResponse;
import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.usuario.dto.LoginRequest;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.service.CredenciaisInvalidasException;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import br.com.estuda.apoioestudos.usuario.service.UsuarioService;

/**
 * Login da equipe, só na instância administrativa. Aceita apenas contas ativas de
 * administração e registra na auditoria tanto o acesso quanto a tentativa recusada.
 * Sem transação própria: a recusa é gravada mesmo com a exceção lançada em seguida.
 */
@Service
@Profile("admin")
public class AutenticacaoAdministrativaService {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final RegistroAuditoriaRepository auditoria;

    public AutenticacaoAdministrativaService(
        UsuarioService usuarioService,
        JwtService jwtService,
        RegistroAuditoriaRepository auditoria
    ) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
        this.auditoria = auditoria;
    }

    public TokenAdministrativoResponse entrar(LoginRequest request) {
        var conta = usuarioService.verificarCredenciais(request)
            .filter(u -> u.isAtivo() && u.getPerfil().getTipo() == TipoPerfil.ADMINISTRACAO);
        if (conta.isEmpty()) {
            auditoria.save(new RegistroAuditoria(null, AcaoAdministrativa.LOGIN_ADMINISTRATIVO_RECUSADO,
                null, "E-mail informado: " + request.email()));
            throw new CredenciaisInvalidasException();
        }
        var usuario = conta.get();
        auditoria.save(new RegistroAuditoria(
            usuario.getId(), AcaoAdministrativa.LOGIN_ADMINISTRATIVO, usuario.getId(), null));
        return new TokenAdministrativoResponse(
            jwtService.gerarToken(usuario), "Bearer", jwtService.getValidadeEmSegundos());
    }
}
