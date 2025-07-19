package com.example.visionextreme.util.service;

import com.example.visionextreme.repository.iface.AuthCodeRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class Oauth2Service {
    private final AuthCodeRepository authCodeRepository;

    public Oauth2Service(AuthCodeRepository repository) {
        this.authCodeRepository = repository;
    }

    public final String registerJwtToken(String token) {
        String code = UUID.randomUUID().toString();
        this.authCodeRepository.saveCodeTokenPair(code, token);
        return code;
    }

    public final String consumeCode(String code) {
        return this.authCodeRepository.removeCodeTokenPair(code);
    }
}
