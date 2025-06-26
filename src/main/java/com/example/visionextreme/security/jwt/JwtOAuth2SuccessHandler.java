package com.example.visionextreme.security.jwt;

import com.example.visionextreme.service.Oauth2Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtOAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final JwtUtil jwtUtil;
    private final Oauth2Service oauth2Service;

    @Value("${spring.app.login.success.redirect-url}")
    private String loginSuccessRedirectUrl;

    public JwtOAuth2SuccessHandler(JwtUtil jwtUtil, Oauth2Service oauth2Service) {
        this.jwtUtil = jwtUtil;
        this.oauth2Service = oauth2Service;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        String jwt = this.jwtUtil.generateTokenFromUserEmail(email);
        String code = this.oauth2Service.registerJwtToken(jwt);

        String redirectUrl = this.loginSuccessRedirectUrl + "/#code=" + code;
        response.sendRedirect(redirectUrl);
    }
}
