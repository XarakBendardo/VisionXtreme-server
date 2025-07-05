package com.example.visionextreme.service;

import com.example.visionextreme.dto.Project;
import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    public static class ProjectAlreadyExistsException extends RuntimeException {
        public ProjectAlreadyExistsException(String userName, String projectName) {
            super("Project '" + projectName + "' already exists for user '" + userName + "'.");
        }
    }
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<String> getUserProjectList(String userName) {
        return this.projectRepository.getUserProjectList(userName);
    }

    public Project createProject(String userName, String projectName) throws ProjectAlreadyExistsException {
        if(this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectAlreadyExistsException(userName, projectName);
        }
        return this.projectRepository.createProject(userName, projectName);
    }
}
