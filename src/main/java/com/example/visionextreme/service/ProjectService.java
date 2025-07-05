package com.example.visionextreme.service;

import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<String> getUserProjectList(String userName) {
        return this.projectRepository.getUserProjectList(userName);
    }
}
