package com.example.visionextreme.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;

    private final List<RequestMatcher> excludedRequestMatchers = List.of(
            request -> request.getRequestURI().startsWith("/api/oauth/exchange-code"),
            request -> request.getRequestURI().startsWith("/api/oauth/login")
        );

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        if (!this.endpointRequiresJwt(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            throw new InsufficientAuthenticationException("Authorization token is missing");
        }

        String token = header.substring(7);
        jwtUtil.validateJwtToken(token);

        String email = jwtUtil.getUserEmailFromJwtToken(token);
        var auth = new UsernamePasswordAuthenticationToken(email, null, List.of());

        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }

    private boolean endpointRequiresJwt(HttpServletRequest request) {
        return this.excludedRequestMatchers.stream()
                .noneMatch(m -> m.matches(request));
    }
}

