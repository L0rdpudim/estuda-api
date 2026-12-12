package br.com.estuda.apoioestudos.administracao.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.administracao.entity.AcaoAdministrativa;
import br.com.estuda.apoioestudos.administracao.entity.RegistroAuditoria;
import br.com.estuda.apoioestudos.administracao.repository.RegistroAuditoriaRepository;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.EmailJaCadastradoException;

/**
 * Cria contas nominais de administração (RN-036). Não há endpoint que chame este service:
 * ele só é usado pelo comando interno {@code CriarAdministradorRunner}.
 */
@Service
public class AdministradorService {

    /** Mínimo maior que o do cadastro público (8): a conta de administração vale mais. */
    static final int SENHA_MINIMA = 12;

    private final UsuarioRepository usuarioRepository;
    private final RegistroAuditoriaRepository auditoria;
    private final PasswordEncoder passwordEncoder;

    public AdministradorService(
        UsuarioRepository usuarioRepository,
        RegistroAuditoriaRepository auditoria,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.auditoria = auditoria;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, String origem) {
        String emailNormalizado = Objects.requireNonNullElse(email, "").trim().toLowerCase(Locale.ROOT);
        if (!emailNormalizado.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        if (senha == null || senha.length() < SENHA_MINIMA
            || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "A senha de administração deve ter ao menos " + SENHA_MINIMA
                    + " caracteres e no máximo 72 bytes.");
        }
        // Execução única e manual: a consulta prévia basta; o índice único segura o resto.
        if (usuarioRepository.buscarPorEmail(emailNormalizado).isPresent()) {
            throw new EmailJaCadastradoException();
        }

        Usuario conta = usuarioRepository.saveAndFlush(new Usuario(
            nome, emailNormalizado, passwordEncoder.encode(senha), TipoPerfil.ADMINISTRACAO));
        auditoria.save(new RegistroAuditoria(null, AcaoAdministrativa.CONTA_ADMINISTRATIVA_CRIADA,
            conta.getId(), "Criada por script interno (" + origem + ")"));
        return conta;
    }
}
