package br.com.estuda.apoioestudos.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import br.com.estuda.apoioestudos.common.ApiExceptionHandler;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Uma cadeia de segurança por instância (#026). Ambas negam por padrão; só existem no servidor
 * web (o comando interno criar-admin roda sem web e sem filtros).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Instância pública (sem o perfil admin): estudantes, professores e visitantes. */
    @Bean
    @Profile("!admin")
    @ConditionalOnWebApplication
    SecurityFilterChain cadeiaPublica(HttpSecurity http, JwtService jwt, UsuarioRepository usuarios,
        @Value("${app.cors.origens:}") List<String> origens) throws Exception {
        return base(http, JwtAuthenticationFilter.publico(jwt, usuarios))
            .cors(cors -> cors.configurationSource(cors(origens)))
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/api/v1/status",
                    "/api/v1/auth/cadastro",
                    "/api/v1/auth/login",
                    // Página de erro do Spring: sem isso, um 404/500 de visitante vira 401.
                    "/error"
                ).permitAll()
                // Catálogo público: visitantes leem conteúdos publicados sem login (RN-037).
                .requestMatchers(HttpMethod.GET, "/api/v1/catalogo/**").permitAll()
                .requestMatchers("/api/v1/professores/**").hasRole("PROFESSOR")
                .requestMatchers("/api/v1/estudantes/**").hasRole("ESTUDANTE")
                .anyRequest().authenticated())
            .build();
    }

    /** Instância administrativa (perfil admin): só a equipe, só em /admin/**. */
    @Bean
    @Profile("admin")
    @ConditionalOnWebApplication
    SecurityFilterChain cadeiaAdministrativa(HttpSecurity http, JwtService jwt, UsuarioRepository usuarios)
        throws Exception {
        return base(http, JwtAuthenticationFilter.administrativo(jwt, usuarios))
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/api/v1/status", "/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/admin/api/v1/auth/login").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .build();
    }

    /**
     * CORS só para os endereços exatos do site (#024), nunca curinga: sem credenciais de navegador (o token
     * vai no cabeçalho Authorization). A instância administrativa não libera CORS para ninguém.
     */
    static UrlBasedCorsConfigurationSource cors(List<String> origens) {
        var fonte = new UrlBasedCorsConfigurationSource();
        var permitidas = origens.stream().map(String::strip).filter(o -> !o.isEmpty()).toList();
        if (permitidas.isEmpty()) {
            return fonte;
        }
        permitidas.forEach(origem -> {
            if (!origem.matches("https?://[A-Za-z0-9.-]+(:\\d{1,5})?")) {
                throw new IllegalStateException("Origem de CORS inválida (use esquema://host[:porta]): " + origem);
            }
        });
        var config = new CorsConfiguration();
        config.setAllowedOrigins(permitidas);
        config.setAllowedMethods(List.of("GET", "POST", "PUT"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);
        fonte.registerCorsConfiguration("/api/v1/**", config);
        return fonte;
    }

    private static HttpSecurity base(HttpSecurity http, JwtAuthenticationFilter filtro) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, e) -> ApiExceptionHandler.escrever(
                    response, HttpServletResponse.SC_UNAUTHORIZED, "Autenticação necessária."))
                .accessDeniedHandler((request, response, e) -> ApiExceptionHandler.escrever(
                    response, HttpServletResponse.SC_FORBIDDEN, "Acesso negado.")))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(filtro, UsernamePasswordAuthenticationFilter.class);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
