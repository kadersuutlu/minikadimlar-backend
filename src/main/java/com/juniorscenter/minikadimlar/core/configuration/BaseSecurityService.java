package com.juniorscenter.minikadimlar.core.configuration;

import com.juniorscenter.minikadimlar.core.filters.JwtAuthFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.core.env.Environment;
import java.util.Arrays;

@Configuration
public class BaseSecurityService {

    private final JwtAuthFilter jwtAuthFilter;
    private final Environment environment;

    private static final String[] WHITE_LIST_URLS = {
            "/",
            "/h2-console/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/api/auth/**"
    };

    public BaseSecurityService(JwtAuthFilter jwtAuthFilter, Environment environment) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.environment = environment;
    }

    public HttpSecurity configureCoreSecurity(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(req -> {
                    boolean isDev = Arrays.asList(environment.getActiveProfiles()).contains("dev");
                    if (isDev) {
                        req.requestMatchers(WHITE_LIST_URLS).permitAll()
                           .requestMatchers("/api/baby/**").permitAll();
                    } else {
                        req.requestMatchers(WHITE_LIST_URLS).permitAll();
                    }
                    // any other requests will be secured by SecurityConfiguration
                })
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return httpSecurity;
    }

}
