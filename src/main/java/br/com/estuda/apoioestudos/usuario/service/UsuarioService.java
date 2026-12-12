package br.com.estuda.apoioestudos.usuario.service;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.usuario.dto.AutenticacaoResponse;
import br.com.estuda.apoioestudos.usuario.dto.CadastroUsuarioRequest;
import br.com.estuda.apoioestudos.usuario.dto.LoginRequest;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    /** Hash com o mesmo custo dos reais, comparado quando o e-mail não existe. */
    private final String hashFicticio;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFicticio = passwordEncoder.encode("hash-ficticio-para-tempo-constante");
    }

    @Transactional
    public AutenticacaoResponse cadastrar(CadastroUsuarioRequest request) {
        validarTamanhoSenha(request.senha());
        Usuario usuario = new Usuario(
            request.nome().trim(),
            normalizarEmail(request.email()),
            passwordEncoder.encode(request.senha()),
            request.tipoPerfil().perfil()
        );

        // A unicidade do e-mail é garantida pelo índice uk_tb_usuario_email_ci, que também
        // cobre cadastros simultâneos; não há consulta prévia.
        try {
            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            if (violacaoDeEmailDuplicado(exception)) {
                throw new EmailJaCadastradoException();
            }
            throw exception;
        }

        return criarResposta(usuario);
    }

    @Transactional(readOnly = true)
    public AutenticacaoResponse autenticar(LoginRequest request) {
        return verificarCredenciais(request)
            .filter(Usuario::podeUsarApiPublica)
            .map(this::criarResposta)
            .orElseThrow(CredenciaisInvalidasException::new);
    }

    /**
     * Devolve a conta se e-mail e senha conferem, sem olhar perfil nem situação (cada login
     * aplica a sua regra). O BCrypt roda sempre, até para e-mail inexistente: o tempo de
     * resposta igual impede descobrir quais e-mails estão cadastrados (CT-011).
     */
    public Optional<Usuario> verificarCredenciais(LoginRequest request) {
        validarTamanhoSenha(request.senha());
        var conta = usuarioRepository.buscarPorEmail(normalizarEmail(request.email()));
        boolean senhaConfere = passwordEncoder.matches(
            request.senha(), conta.map(Usuario::getSenhaHash).orElse(hashFicticio));
        return conta.filter(usuario -> senhaConfere);
    }

    private AutenticacaoResponse criarResposta(Usuario usuario) {
        var perfil = usuario.getPerfil();
        return new AutenticacaoResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            perfil.getTipo(),
            perfil.getStatusValidacaoProfessor(),
            jwtService.gerarToken(usuario),
            "Bearer",
            jwtService.getValidadeEmSegundos()
        );
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validarTamanhoSenha(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "A senha deve possuir no máximo 72 bytes em UTF-8."
            );
        }
    }

    /**
     * Usa o SQLSTATE 23505 (unique_violation), que não depende do idioma do servidor:
     * o nome da constraint extraído pelo Hibernate vem nulo com mensagens em português.
     * O e-mail é a única chave única que um cadastro pode violar (as PKs são geradas).
     */
    private boolean violacaoDeEmailDuplicado(Throwable exception) {
        for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
            if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
