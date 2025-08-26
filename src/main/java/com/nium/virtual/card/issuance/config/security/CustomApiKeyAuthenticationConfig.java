package com.nium.virtual.card.issuance.config.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@EnableWebSecurity
public class CustomApiKeyAuthenticationConfig {
    @Value("${security.api.key}")
    private String apiKey;

    private static final String ACTUATOR_PATH = "/actuator/**";
    private static final String METRICS_PATH = "/metrics";
    private static final String SWAGGER_PATH = "/swagger-ui/**";
    private static final String SWAGGER_PATH_HTML = "/swagger-ui.html";
    private static final String API_DOCS_PATH = "/v3/api-docs/**";
    private static final String API_DOCS_FILE_PATH = "/v3/api-docs.*";

       @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .requestCache(RequestCacheConfigurer::disable)
                .authorizeHttpRequests(req -> req
                        .requestMatchers(ACTUATOR_PATH, METRICS_PATH, SWAGGER_PATH_HTML, SWAGGER_PATH, API_DOCS_PATH, API_DOCS_FILE_PATH).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new ApiKeyAuthFilter(apiKey), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
