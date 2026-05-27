package com.juniorjaimes.practica1CyberShield.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class ApiKeyAuthFilter extends OncePerRequestFilter{
    private static final String MASTER_AUDIT_TOKEN = "CS-SECURE-BOARD-2026-XYZ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Intentar extraer del Header o de los parámetros de la URL
        String requestToken = request.getHeader("X-Audit-Token");
        if (requestToken == null || requestToken.trim().isEmpty()) {
            requestToken = request.getParameter("token");
        }

        // 2. Si hay un token, validarlo contra nuestro secreto de infraestructura
        if (requestToken != null && requestToken.equals(MASTER_AUDIT_TOKEN)) {
            ApiKeyAuthenticationToken authenticatedUser = new ApiKeyAuthenticationToken(requestToken, true);
            // Inyectamos el usuario autenticado en el contexto de Spring para esa petición específica
            SecurityContextHolder.getContext().setAuthentication(authenticatedUser);
        } else if (requestToken != null) {
            // Si mandaron un token pero es inválido, cortamos el flujo de inmediato de forma segura
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("CyberShield: Invalid Security Token Access Denied.");
            return;
        }

        // Continuar con la cadena de filtros estándar
        filterChain.doFilter(request, response);
    }
}
