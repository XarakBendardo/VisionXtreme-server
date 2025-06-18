package com.example.visionextreme.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/oauth")
public class Oath2TestController {
    /**
     * Front‑end starts here. It merely asks,
     * “Where should I send the user to log in with Google?”
     */
    @GetMapping("/login")
    public Map<String,String> googleLoginUrl(HttpServletRequest request) {
        String authorizeUrl = request.getContextPath()
                + "/api/oauth/authorize/google";
        return Map.of("url", authorizeUrl);
    }
}
