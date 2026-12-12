package br.com.estuda.apoioestudos.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import br.com.estuda.apoioestudos.common.ApiExceptionHandler;
import br.com.estuda.apoioestudos.usuario.repository.UsuarioRepository;
import br.com.estuda.apoioestudos.usuario.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // Só no servidor web: o comando interno criar-admin roda sem web e sem filtros.
    @Bean
    @ConditionalOnWebApplication
    SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        JwtService jwtService,
        UsuarioRepository usuarioRepository
    ) throws Exception {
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
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtService, usuarioRepository),
                UsernamePasswordAuthenticationFilter.class
            )
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
