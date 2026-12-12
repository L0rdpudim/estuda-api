package br.com.estuda.apoioestudos.administracao;

import java.io.Console;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import br.com.estuda.apoioestudos.administracao.service.AdministradorService;

/**
 * Comando interno que cria uma conta de administração e encerra, sem subir o servidor web
 * (perfil {@code criar-admin}). Nome e e-mail vêm de ADMIN_NOME e ADMIN_EMAIL; a senha é
 * digitada no terminal (sem eco) ou, sem terminal, lida de ADMIN_SENHA. Nunca vai para o log.
 */
@Component
@Profile("criar-admin")
class CriarAdministradorRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CriarAdministradorRunner.class);

    private final AdministradorService administradorService;
    private final Environment env;

    CriarAdministradorRunner(AdministradorService administradorService, Environment env) {
        this.administradorService = administradorService;
        this.env = env;
    }

    @Override
    public void run(ApplicationArguments args) {
        String nome = env.getRequiredProperty("ADMIN_NOME");
        String email = env.getRequiredProperty("ADMIN_EMAIL");
        String senha = env.getProperty("ADMIN_SENHA");
        var conta = administradorService.criar(nome, email, senha != null ? senha : lerSenha(),
            "usuário do sistema: " + System.getProperty("user.name"));
        log.info("Conta de administração criada (id {}).", conta.getId());
    }

    private static String lerSenha() {
        Console console = System.console();
        if (console == null) {
            throw new IllegalStateException("Sem terminal interativo: informe a senha em ADMIN_SENHA.");
        }
        char[] senha = console.readPassword("Senha da conta de administração: ");
        char[] confirmacao = console.readPassword("Confirme a senha: ");
        try {
            if (senha == null || !Arrays.equals(senha, confirmacao)) {
                throw new IllegalArgumentException("As senhas não conferem.");
            }
            return new String(senha);
        } finally {
            if (senha != null) Arrays.fill(senha, '\0');
            if (confirmacao != null) Arrays.fill(confirmacao, '\0');
        }
    }
}
