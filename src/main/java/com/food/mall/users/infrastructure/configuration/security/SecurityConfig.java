package com.food.mall.users.infrastructure.configuration.security;

import com.food.mall.users.infrastructure.exceptionhandler.SecurityErrorHandler;
import com.food.mall.users.infrastructure.out.security.adapter.JwtTokenProviderAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String LOGIN_URL = "/api/v1/auth/login";
    private static final String CREATE_CLIENT_URL = "/api/v1/users/roles/client";
    private static final String[] PUBLIC_DOCS = {"/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**"};
    private static final String ROLE_PREFIX = "ROLE_";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter,
                                                   SecurityErrorHandler securityErrorHandler) {
        http
                // CSRF protects cookie-based sessions; this API is stateless and authenticates
                // with a bearer token in the Authorization header, which browsers never send automatically
                // stateless REST API with bearer tokens: no session, no CSRF
                .csrf(AbstractHttpConfigurer::disable) // NOSONAR: stateless JWT API without cookies
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, LOGIN_URL).permitAll()
                        // clients self-register, so they have no token yet
                        .requestMatchers(HttpMethod.POST, CREATE_CLIENT_URL).permitAll()
                        .requestMatchers(PUBLIC_DOCS).permitAll()
                        // role checks live on each endpoint with @PreAuthorize
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler));
        return http.build();
    }

    // maps the "role" claim to ROLE_<name> so hasRole() works
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(JwtTokenProviderAdapter.ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix(ROLE_PREFIX);

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
}