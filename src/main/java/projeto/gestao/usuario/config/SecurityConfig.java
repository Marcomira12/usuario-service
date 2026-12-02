package projeto.gestao.usuario.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

    	http
        .csrf(csrf -> csrf.disable())

        .sessionManagement(session -> session
            .sessionCreationPolicy(
                SessionCreationPolicy.STATELESS))

        .authorizeHttpRequests(auth -> auth

            .requestMatchers(
                "/api/internal/usuarios/autenticacao/**"
            ).permitAll()

            // TEMPORARIO PARA TESTES LOCAIS
            .requestMatchers(
                HttpMethod.GET,
                "/api/admin/usuarios"
            ).permitAll()

            .anyRequest().denyAll()
        );

    return http.build();
    }
}