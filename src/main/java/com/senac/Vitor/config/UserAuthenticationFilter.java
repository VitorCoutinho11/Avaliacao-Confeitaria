package com.senac.Vitor.config;

import com.senac.Vitor.entity.Usuario;
import com.senac.Vitor.repository.UsuarioRepository;
import com.senac.Vitor.service.JwtTokenService;
import com.senac.Vitor.service.UserDetailsImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Component
public class UserAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Verifica se o endpoint é público. Se for, segue o chain e sai do método.
        if (checkIfEndpointIsPublic(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Se o endpoint NÃO é público, verifica e processa o token.
        String token = recoveryToken(request); // Recupera o token

        if (token != null) {
            String subject = jwtTokenService.getSubjectFromToken(token);
            // Uso de orElseThrow para lidar com o Optional. Se não encontrar, lança exceção.
            Usuario usuario = usuarioRepository.findByLogin(subject)
                    .orElseThrow(() -> new RuntimeException("Usuário do token não encontrado."));

            UserDetailsImpl userDetails = new UserDetailsImpl(usuario);

            // Cria e define o objeto de autenticação no contexto de segurança.
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(userDetails.getUsername(), null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } else {
            // Se o endpoint não é público e o token está ausente, lança o erro.
            // Para melhor prática, você pode lançar uma AuthenticationException para o Spring Security lidar.
            throw new RuntimeException("O token está ausente.");
        }

        filterChain.doFilter(request, response); // Continua o processamento da requisição
    }

    // Recupera o token do cabeçalho Authorization da requisição
    private String recoveryToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null) {
            return authorizationHeader.replace("Bearer ", "");
        }
        return null;
    }

    /**
     * Verifica se o endpoint é público.
     * Retorna true se a URI da requisição corresponder a algum dos ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED.
     */
    private boolean checkIfEndpointIsPublic(HttpServletRequest request) {
        String requestURI = request.getRequestURI();

        return Arrays.stream(SecurityConfiguration.ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED)
                .anyMatch(publicEndpoint -> {
                    // Adaptação para suportar o wildcard (porém requer que ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED
                    // contenha as URIs exatas ou que a adaptação seja feita com regex para ser precisa).
                    // Mantendo sua lógica de prefixo para URLs simples:
                    return requestURI.startsWith(publicEndpoint.replace("/**", ""));
                });
    }
}