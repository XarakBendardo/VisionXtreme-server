package com.example.visionextreme.service;

import com.example.visionextreme.dto.Label;
import com.example.visionextreme.dto.Project;
import com.example.visionextreme.repository.iface.ImageRepository;
import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class ProjectService {
    public static class ProjectAlreadyExistsException extends Exception {
        public ProjectAlreadyExistsException(String userName, String projectName) {
            super("Project '" + projectName + "' already exists for user '" + userName + "'.");
        }
    }

    public static class ProjectDoesntExistException extends Exception {
        public ProjectDoesntExistException(String userName, String projectName) {
            super("Project '" + projectName + "' does not exists for user '" + userName + "'.");
        }
    }

    private final ProjectRepository projectRepository;
    private final ImageRepository imageRepository;

    public ProjectService(ProjectRepository projectRepository, ImageRepository imageRepository) {
        this.projectRepository = projectRepository;
        this.imageRepository = imageRepository;
    }

    public List<String> getUserProjectList(String userName) {
        return this.projectRepository.getUserProjectList(userName);
    }

    public Project createProject(String userName, String projectName) throws ProjectAlreadyExistsException {
        if (this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectAlreadyExistsException(userName, projectName);
        }
        return this.projectRepository.createProject(userName, projectName);
    }

    public void uploadImageChunk(
            String userName,
            String projectName,
            List<MultipartFile> images,
            int chunkNumber) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        if (chunkNumber == 0) {
            this.imageRepository.deleteImages(userName, projectName);
        }
        this.imageRepository.saveImages(userName, projectName, images);
    }

    public void updateLabels(
            String userName,
            String projectName,
            Map<String, List<Label>> labels) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.projectRepository.updateLabels(userName, projectName, labels);
    }

    private void throwIfDoesntExist(String userName, String projectName) throws ProjectDoesntExistException {
        if (!this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectDoesntExistException(userName, projectName);
        }
    }
}
