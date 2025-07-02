package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.AuthCodeRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MapAuthCodeRepository implements AuthCodeRepository {
    private final Map<String, String> code2Token = new ConcurrentHashMap<>();

    public final void saveCodeTokenPair(String code, String token) {
        this.code2Token.put(code, token);
    }

    public final String removeCodeTokenPair(String code) {
        try {
            return this.code2Token.remove(code);
        }
        catch (Exception e) {
            return null;
        }
    }
}
