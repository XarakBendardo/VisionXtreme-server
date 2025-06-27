package com.example.visionextreme.controller;

import com.example.visionextreme.dto.CodeExchangeRequest;
import com.example.visionextreme.dto.CodeExchangeResponse;
import com.example.visionextreme.service.Oauth2Service;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestController
@RequestMapping("/api/oauth")
public class Oath2Controller {
    private final Oauth2Service oauth2Service;

    public Oath2Controller(Oauth2Service oauth2Service) {
        this.oauth2Service = oauth2Service;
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
        return ResponseEntity.ok(new CodeExchangeResponse(token));
    }
}
