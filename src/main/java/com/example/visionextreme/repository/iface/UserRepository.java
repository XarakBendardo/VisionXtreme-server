package com.example.visionextreme.repository.iface;

public interface UserRepository {
    void createUser(String username);
    boolean userExists(String username);
}
