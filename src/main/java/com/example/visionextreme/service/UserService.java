package com.example.visionextreme.service;

import com.example.visionextreme.repository.iface.ProjectRepository;
import com.example.visionextreme.repository.iface.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public UserService(UserRepository userRepository, ProjectRepository projectRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    public void createIfDoesntExist(String username) {
        if (!this.userRepository.userExists(username)) {
            this.userRepository.createUser(username);
            this.projectRepository.createUserProjectsDir(username);
        }
    }

    public List<String> getUserProjectList(String userName) {
        return this.projectRepository.getUserProjectList(userName);
    }
}
