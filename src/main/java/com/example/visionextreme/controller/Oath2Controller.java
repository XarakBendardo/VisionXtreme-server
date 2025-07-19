package com.example.visionextreme.controller;

import com.example.visionextreme.dto.network.CodeExchangeRequest;
import com.example.visionextreme.dto.network.CodeExchangeResponse;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.util.service.Oauth2Service;
import com.example.visionextreme.util.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestController
@RequestMapping("/api/oauth")
public class Oath2Controller {
    private final JwtUtil jwtUtil;
    private final Oauth2Service oauth2Service;
    private final UserService userService;

    public Oath2Controller(JwtUtil jwtUtil, Oauth2Service oauth2Service, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.oauth2Service = oauth2Service;
        this.userService = userService;
    }

    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {
        response.sendRedirect("http://localhost:8080/api/oauth/authorize/google");
    }

    @PostMapping("exchange-code")
    public final ResponseEntity<CodeExchangeResponse> exchangeCodeToToken(@RequestBody CodeExchangeRequest request) {
        if (request.code() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authorization code missing.");
        }
        String token = this.oauth2Service.consumeCode(request.code());
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authorization code.");
        }

        String username = this.jwtUtil.getUserEmailFromJwtToken(token);
        this.userService.createIfDoesntExist(username);
        return ResponseEntity.ok(new CodeExchangeResponse(token));
    }
}
