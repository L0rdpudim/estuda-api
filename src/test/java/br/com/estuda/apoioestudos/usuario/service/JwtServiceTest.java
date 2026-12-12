package br.com.estuda.apoioestudos.usuario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    private static final String SEGREDO = "mesmo-segredo-nas-duas-instancias-1234567890";

    private final JwtService publico = new JwtService(SEGREDO, Duration.ofHours(1), "estuda-publico", "estuda-publico");
    private final JwtService administrativo = new JwtService(SEGREDO, Duration.ofMinutes(15), "estuda-admin", "estuda-admin");

    @Test
    @DisplayName("Token de uma instância é recusado na outra, mesmo com a mesma chave (CT-036)")
    void tokensNaoCruzamInstancias() {
        Usuario usuario = new Usuario("Ana", "ana@example.com", "$2a$12$hash", TipoPerfil.ESTUDANTE);
        ReflectionTestUtils.setField(usuario, "id", 5L);

        String tokenPublico = publico.gerarToken(usuario);
        String tokenAdministrativo = administrativo.gerarToken(usuario);

        assertThat(publico.validarToken(tokenPublico)).isEqualTo(5L);
        assertThat(administrativo.validarToken(tokenAdministrativo)).isEqualTo(5L);
        assertThatThrownBy(() -> administrativo.validarToken(tokenPublico)).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> publico.validarToken(tokenAdministrativo)).isInstanceOf(JwtException.class);
    }
}
