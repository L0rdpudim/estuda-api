package br.com.estuda.apoioestudos.usuario.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.estuda.apoioestudos.usuario.entity.Usuario;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey chave;
    private final JwtParser parser;
    private final Duration validade;

    public JwtService(
        @Value("${app.jwt.secret:}") String segredo,
        @Value("${app.jwt.expiration:PT1H}") Duration validade
    ) {
        if (validade.isZero() || validade.isNegative()) {
            throw new IllegalArgumentException(
                "A configuração app.jwt.expiration deve ser positiva."
            );
        }

        this.chave = segredo == null || segredo.isBlank()
            ? Jwts.SIG.HS256.key().build()
            : criarChaveConfigurada(segredo);
        this.parser = Jwts.parser().verifyWith(chave).build();
        this.validade = validade;
    }

    private SecretKey criarChaveConfigurada(String segredo) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                "A configuração app.jwt.secret deve possuir ao menos 32 bytes."
            );
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    /**
     * O token só identifica o usuário. Perfil, status e situação da conta são lidos do banco
     * a cada requisição, então desativação e validação valem na hora, e o token não carrega
     * dados pessoais (o conteúdo de um JWT é legível por quem o possui).
     */
    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
            .subject(usuario.getId().toString())
            .issuedAt(Date.from(agora))
            .expiration(Date.from(agora.plus(validade)))
            .signWith(chave)
            .compact();
    }

    /** Valida assinatura e expiração e devolve o ID do usuário; lança JwtException se inválido. */
    public Long validarToken(String token) {
        return Long.valueOf(parser.parseSignedClaims(token).getPayload().getSubject());
    }

    public long getValidadeEmSegundos() {
        return validade.toSeconds();
    }
}
