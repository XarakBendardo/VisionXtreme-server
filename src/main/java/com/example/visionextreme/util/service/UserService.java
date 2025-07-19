package com.example.visionextreme.util.service;

import com.example.visionextreme.repository.iface.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void createIfDoesntExist(String username) {
        if (!this.userRepository.userExists(username)) {
            this.userRepository.createUser(username);
        }
    }
}
