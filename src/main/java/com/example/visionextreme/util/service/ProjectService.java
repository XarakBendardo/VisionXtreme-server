package com.example.visionextreme.util.service;

import com.example.visionextreme.dto.domain.Label;
import com.example.visionextreme.dto.domain.Project;
import com.example.visionextreme.exception.project.ProjectAlreadyExistsException;
import com.example.visionextreme.exception.project.ProjectDoesntExistException;
import com.example.visionextreme.exception.user.UserDoesntExistException;
import com.example.visionextreme.repository.iface.ImageRepository;
import com.example.visionextreme.repository.iface.LabelRepository;
import com.example.visionextreme.repository.iface.ProjectRepository;
import com.example.visionextreme.repository.iface.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ImageRepository imageRepository;
    private final LabelRepository labelRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, ImageRepository imageRepository, LabelRepository labelRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.imageRepository = imageRepository;
        this.labelRepository = labelRepository;
        this.userRepository = userRepository;
    }

    public List<String> getUserProjectList(String userName) throws UserDoesntExistException {
        if (!this.userRepository.userExists(userName)) {
            throw new UserDoesntExistException(userName);
        }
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
            this.labelRepository.deleteLabels(userName, projectName);
        }
        this.imageRepository.saveImages(userName, projectName, images);
        this.labelRepository.initLabelsForImages(userName, projectName, images);
    }

    public void updateLabels(
            String userName,
            String projectName,
            Map<String, List<Label>> updateLabelsInfo) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.labelRepository.updateLabels(userName, projectName, updateLabelsInfo);
    }

    public void updateProjectLabels(
            String userName,
            String projectName,
            List<String> labels
    ) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.labelRepository.updateProjectLabels(userName, projectName, labels);
    }

    private void throwIfDoesntExist(String userName, String projectName) throws ProjectDoesntExistException {
        if (!this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectDoesntExistException(userName, projectName);
        }
    }
}
