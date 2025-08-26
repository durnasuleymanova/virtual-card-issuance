package com.nium.virtual.card.issuance.config.security;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

public class ApiKeyAuthFilter extends OncePerRequestFilter {
    @Value("${security.api.key}")
    private String apiKey;
    private static final String HEADER_NAME = "api-key";

    public ApiKeyAuthFilter(String apiKey) {
        this.apiKey = apiKey;
    }

    private static final List<String> EXCLUDED_URLS = List.of(
        "/v3/api-docs",
        "/v3/api-docs/",
        "/v3/api-docs/",
        "/swagger-ui.html",
        "/swagger-ui/",
        "/webjars/"
    );

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (isExcluded(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        String requestKey = request.getHeader(HEADER_NAME);

        if (!apiKey.equals(requestKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Invalid API Key");
            return;
        }

        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken("apiKey", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    private boolean isExcluded(String path) {
        return EXCLUDED_URLS.stream().anyMatch(path::startsWith);
    }
}
