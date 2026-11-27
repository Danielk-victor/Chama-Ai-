package br.com.chamaai.compartilhado;

import br.com.chamaai.auth.JwtAuthFilter;
import br.com.chamaai.auth.JwtService;
import br.com.chamaai.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuração de segurança: API sem estado (stateless) com JWT.
 * Rotas públicas, rotas autenticadas e rotas por perfil (ROLE_PRESTADOR, ROLE_ADMIN...).
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtro(HttpSecurity http, JwtService jwtService, UsuarioRepository usuarios)
            throws Exception {
        http
            // API REST com token no cabeçalho: não usa cookies de sessão, então CSRF não se aplica.
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Sem token (ou token inválido) devolve 401 em vez de redirecionar para uma tela de login.
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/auth/cadastro", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categorias", "/api/cidades", "/api/prestadores/**").permitAll()
                .requestMatchers("/actuator/health", "/error",
                                 "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Área do prestador: somente usuários com tipo PRESTADOR.
                .requestMatchers("/api/prestador/**").hasRole("PRESTADOR")
                // Todo o resto exige login.
                .anyRequest().authenticated())
            // O filtro JWT NÃO é um @Bean de propósito: assim o Spring Boot não o registra duas vezes.
            .addFilterBefore(new JwtAuthFilter(jwtService, usuarios), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Senhas são guardadas apenas como hash BCrypt (RNF03). */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** CORS: só o domínio do front-end (variável CORS_ORIGENS) pode chamar a API pelo navegador. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origens}") String[] origens) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origens));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/api/**", config);
        return fonte;
    }
}
