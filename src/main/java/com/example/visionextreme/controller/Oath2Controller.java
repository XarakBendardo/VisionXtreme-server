package com.example.visionextreme.controller;

import com.example.visionextreme.service.Oauth2Service;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public final ResponseEntity<String> exchangeCodeToToken(@RequestBody String code) {
        String token = this.oauth2Service.consumeCode(code);
        if (token != null) {
            return ResponseEntity.ok(token);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid code");
    }

}
