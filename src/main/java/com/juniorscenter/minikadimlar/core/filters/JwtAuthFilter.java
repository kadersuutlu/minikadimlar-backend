package com.juniorscenter.minikadimlar.core.filters;

import com.juniorscenter.minikadimlar.core.jwt.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwtHeader = request.getHeader("Authorization");
        if (jwtHeader == null) {
            logAuthFailure(request, "missing Authorization header");
            filterChain.doFilter(request, response);
            return;
        }

        String trimmed = jwtHeader.trim();
        if (!trimmed.toLowerCase(Locale.ROOT).startsWith("bearer")) {
            logAuthFailure(request, "Authorization header does not use Bearer scheme");
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = trimmed.substring("bearer".length()).trim();
        if (jwt.isEmpty()) {
            logAuthFailure(request, "Bearer token is empty");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String email = jwtService.extractEmail(jwt);
            List<String> roles = jwtService.extractRoles(jwt);
            if (roles == null) {
                roles = List.of();
            }

            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            if (Boolean.TRUE.equals(jwtService.validateToken(jwt, email))) {
                UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, null, authorities);
                token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(token);
            } else {
                logAuthFailure(request, "JWT validation returned false");
            }
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            logAuthFailure(request, "JWT parse/validation failed: " + ex.getClass().getSimpleName());
        }

        filterChain.doFilter(request, response);
    }

    private void logAuthFailure(HttpServletRequest request, String reason) {
        if (!isAccountAuthEndpoint(request)) {
            return;
        }

        String header = request.getHeader("Authorization");
        int tokenLength = 0;
        int tokenPartCount = 0;
        if (header != null) {
            String trimmed = header.trim();
            if (trimmed.toLowerCase(Locale.ROOT).startsWith("bearer")) {
                String token = trimmed.substring("bearer".length()).trim();
                tokenLength = token.length();
                tokenPartCount = token.isEmpty() ? 0 : token.split("\\.", -1).length;
            }
        }

        logger.warn(
                "JWT authentication failed for {} {}: {} (authorizationHeaderPresent={}, tokenLength={}, jwtPartCount={})",
                request.getMethod(),
                request.getRequestURI(),
                reason,
                header != null,
                tokenLength,
                tokenPartCount
        );
    }

    private boolean isAccountAuthEndpoint(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return "/api/auth/account".equals(uri) || "/api/auth/change-password".equals(uri);
    }
}
