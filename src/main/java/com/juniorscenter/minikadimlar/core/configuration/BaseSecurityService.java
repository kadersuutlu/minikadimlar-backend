package com.juniorscenter.minikadimlar.core.configuration;

import com.juniorscenter.minikadimlar.core.filters.JwtAuthFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;

@Configuration
public class BaseSecurityService {

    private final JwtAuthFilter jwtAuthFilter;

    private static final String[] WHITE_LIST_URLS = {
            "/",
            "/index.html",
            "/gizlilik-politikasi",
            "/gizlilik-politikasi.html",
            "/kullanim-kosullari",
            "/kullanim-kosullari.html",
            "/hesap-silme",
            "/hesap-silme.html",
            "/favicon.ico",
            "/assets/**",
            "/h2-console/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/v3/api-docs/**"
    };

    public BaseSecurityService(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    public HttpSecurity configureCoreSecurity(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"detail\":\"Unauthorized\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"detail\":\"Forbidden\"}");
                        })
                )
                .authorizeHttpRequests(req -> {
                    req.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    req.requestMatchers(WHITE_LIST_URLS).permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/verify-email").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/resend-verification-code").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/refresh").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/forgot-password").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/auth/reset-password").permitAll();
                    req.requestMatchers(HttpMethod.GET, "/api/auth/reset-password-link").permitAll();
                    // İçerik ekleme ve silme sadece ADMIN rolüne açık
                    req.requestMatchers(HttpMethod.POST, "/api/content", "/api/content/**").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.DELETE, "/api/content/**").hasRole("ADMIN");
                    // Chatbot: içerik yönetimi, cevapsız sorular ve geri bildirim özeti sadece ADMIN
                    req.requestMatchers("/api/chatbot/admin/**").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.POST, "/api/chatbot/knowledge").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.GET, "/api/chatbot/unanswered").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.GET, "/api/chatbot/feedback/summary").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.GET, "/uploads/**").permitAll();
                    req.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return httpSecurity;
    }

}