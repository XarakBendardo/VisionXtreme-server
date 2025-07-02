package com.example.visionextreme.repository.iface;


public interface AuthCodeRepository {
    void saveCodeTokenPair(String code, String token);
    String removeCodeTokenPair(String code);
}
