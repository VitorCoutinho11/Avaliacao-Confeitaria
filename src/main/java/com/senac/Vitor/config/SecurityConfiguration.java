package com.senac.Vitor.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer; // <<-- NOVA IMPORTAÇÃO
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Autowired
    private UserAuthenticationFilter userAuthenticationFilter;

    // Endpoints que NÃO requerem autenticação (Login, Cadastro, Swagger)
    public static final String [] ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED = {
            "/api/usuario/criar",
            "/api/usuario/login",
            "/error", // Adicionado para evitar 403s em páginas de erro

            // 🔓 Swagger/OpenAPI UI
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    // ... (restante dos ENDPOINTS_DONO e ENDPOINTS_CLIENTE)

    // Endpoints que só podem ser acessador por usuários com permissão de DONO (ROLE_DONO)
    public static final String [] ENDPOINTS_DONO = {
            // Ajustei o nome da variável de ENDPOINTS_ADMIN para ENDPOINTS_DONO
            "/users/test/administrator"
    };

    // Endpoints que só podem ser acessador por usuários com permissão de CLIENTE (ROLE_CLIENTE)
    public static final String [] ENDPOINTS_CLIENTE = {
            // Ajustei o nome da variável de ENDPOINTS_CUSTOMER para ENDPOINTS_CLIENTE
            "/users/test/customer"
    };

    /**
     * NOVO BEAN: ESSENCIAL PARA CORRIGIR O 403.
     * Este customizer diz ao Spring Security para ignorar totalmente a cadeia de filtros
     * (incluindo o UserAuthenticationFilter) nas rotas públicas.
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desabilita CSRF, que é geralmente desnecessário para APIs Stateless baseadas em JWT.
                .csrf(csrf -> csrf.disable())

                // Configura a política de sessão como STATELESS, pois a autenticação é baseada em token.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // 1. Permite acesso total às rotas públicas (Embora o WebSecurityCustomizer já faça o trabalho)
                        // Deixamos aqui para compatibilidade e clareza.
                        .requestMatchers(ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED).permitAll()

                        // Permite requisições OPTIONS (necessário para CORS e pré-verificações do browser).
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 2. Define regras de Autorização (Requires Role)
                        .requestMatchers(ENDPOINTS_DONO).hasRole("DONO")
                        .requestMatchers(ENDPOINTS_CLIENTE).hasRole("CLIENTE")

                        // 3. Todas as outras requisições devem ser AUTENTICADAS.
                        .anyRequest().authenticated()
                )
                // Adiciona o filtro JWT customizado antes do filtro padrão de autenticação de login.
                .addFilterBefore(userAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Usa o BCrypt para criptografia de senhas (necessário para login seguro).
        return new BCryptPasswordEncoder();
    }
}