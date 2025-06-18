package com.example.visionextreme.config;


import com.example.visionextreme.security.jwt.JwtAuthFilter;
import com.example.visionextreme.security.jwt.JwtEntryPoint;
import com.example.visionextreme.security.jwt.JwtOAuth2SuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthFilter jwtAuthFilter;
    private final JwtOAuth2SuccessHandler jwtOAuth2SuccessHandler;
    private final JwtEntryPoint jwtEntryPoint;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, JwtOAuth2SuccessHandler jwtOAuth2SuccessHandler, JwtEntryPoint jwtEntryPoint) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.jwtOAuth2SuccessHandler = jwtOAuth2SuccessHandler;
        this.jwtEntryPoint = jwtEntryPoint;
    }
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/oauth/login", "/api/oauth/callback/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(e -> e.authenticationEntryPoint(jwtEntryPoint))
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(endpoint ->
                                endpoint.baseUri("/api/oauth/authorize"))
                        .successHandler(this.jwtOAuth2SuccessHandler)
                        .failureHandler((req,res,ex) ->
                                jwtEntryPoint.commence(req, res,
                                        new BadCredentialsException("OAuth2 failure", ex)))
                )
                .addFilterAfter(jwtAuthFilter, ExceptionTranslationFilter.class)
                .build();
    }
}
