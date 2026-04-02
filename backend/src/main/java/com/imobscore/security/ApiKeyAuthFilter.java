package com.imobscore.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.imobscore.entity.Broker;
import com.imobscore.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    @Value("${security.dashboard.api-key:}")
    private String dashboardApiKey;

    private final AuthService authService;

    public ApiKeyAuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();

        if (path.startsWith("/public") || path.equals("/actuator/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        Broker broker = authenticateBearer(request);
        if (broker != null) {
            var auth = new UsernamePasswordAuthenticationToken(
                    new AuthenticatedUser(broker.getId(), broker.getAgency().getId(), broker.getAccountType().name(), false),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_BROKER"))
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
            filterChain.doFilter(request, response);
            return;
        }

        String key = request.getHeader("X-API-KEY");
        if (dashboardApiKey == null || dashboardApiKey.isBlank() || !dashboardApiKey.equals(key)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Missing or invalid credentials\"}");
            return;
        }

        var auth = new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(null, null, "API_KEY", true),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_DASHBOARD"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    private Broker authenticateBearer(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        return authService.resolveToken(token);
    }
}
