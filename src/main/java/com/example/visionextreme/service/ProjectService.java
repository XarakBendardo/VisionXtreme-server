package com.example.visionextreme.service;

import com.example.visionextreme.dto.domain.Annotation;
import com.example.visionextreme.dto.domain.Bbox;
import com.example.visionextreme.dto.domain.Project;
import com.example.visionextreme.dto.network.LabelsUpdateInfo;
import com.example.visionextreme.exception.image.ImageDoesntExistException;
import com.example.visionextreme.exception.project.InvalidProjectNameException;
import com.example.visionextreme.exception.project.ProjectAlreadyExistsException;
import com.example.visionextreme.exception.project.ProjectDoesntExistException;
import com.example.visionextreme.exception.user.UserDoesntExistException;
import com.example.visionextreme.repository.iface.ImageRepository;
import com.example.visionextreme.repository.iface.AnnotationRepository;
import com.example.visionextreme.repository.iface.ProjectRepository;
import com.example.visionextreme.repository.iface.UserRepository;
import com.example.visionextreme.runner.iface.VLModelRunner;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ImageRepository imageRepository;
    private final AnnotationRepository annotationRepository;
    private final UserRepository userRepository;
    private final VLModelRunner vlModelRunner;

    public ProjectService(
            ProjectRepository projectRepository,
            ImageRepository imageRepository,
            AnnotationRepository annotationRepository,
            UserRepository userRepository, VLModelRunner vlModelRunner) {
        this.projectRepository = projectRepository;
        this.imageRepository = imageRepository;
        this.annotationRepository = annotationRepository;
        this.userRepository = userRepository;
        this.vlModelRunner = vlModelRunner;
    }

    public List<String> getUserProjectList(String userName) throws UserDoesntExistException {
        if (!this.userRepository.userExists(userName)) {
            throw new UserDoesntExistException(userName);
        }
        return this.projectRepository.getUserProjectList(userName);
    }

    public Project createProject(
            String userName,
            String projectName) throws ProjectAlreadyExistsException, InvalidProjectNameException {
        if (projectName == null || projectName.isEmpty()) {
            throw new InvalidProjectNameException(projectName);
        }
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
            this.annotationRepository.deleteAnnotations(userName, projectName);
        }
        this.imageRepository.saveImages(userName, projectName, images);
        this.annotationRepository.initAnnotationsForImages(userName, projectName, images);
    }

    public void updateAnnotations(
            String userName,
            String projectName,
            Map<String, List<Bbox>> updateAnnotationsInfo) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        Map<String, List<Annotation>> updateAnnotationsInfoMapped = this.mapBoxes2Annotations(
                userName,
                projectName,
                updateAnnotationsInfo
        );
        this.annotationRepository.updateAnnotations(userName, projectName, updateAnnotationsInfoMapped);
    }

    public List<String> getImageNameList(String userName, String projectName) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        return this.imageRepository.getImageNameList(userName, projectName);
    }

    public byte[] getImage(
            String userName,
            String projectName,
            String imageName) throws ProjectDoesntExistException, ImageDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        if (!this.imageRepository.imgExist(userName, projectName, imageName)) {
            throw new ImageDoesntExistException(userName, projectName, imageName);
        }
        return this.imageRepository.getImage(userName, projectName, imageName);
    }

    public List<Bbox> getImageAnnotations(
            String userName,
            String projectName,
            String imageName) throws ProjectDoesntExistException, ImageDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        if (!this.imageRepository.imgExist(userName, projectName, imageName)) {
            throw new ImageDoesntExistException(userName, projectName, imageName);
        }
        List<Annotation> annotations = this.annotationRepository.getImageAnnotations(userName, projectName, imageName);
        return this.mapAnnotations2Boxes(userName, projectName, imageName, annotations);
    }

    public List<String> getProjectLabels(String userName, String projectName) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        return this.annotationRepository.getProjectLabels(userName, projectName);
    }
    public void updateLabels(
            String userName,
            String projectName,
            LabelsUpdateInfo labelsUpdateInfo) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.annotationRepository.updateLabels(userName, projectName, labelsUpdateInfo);
    }

    public void runVLModel(String userName, String projectName) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.vlModelRunner.runModel(userName, projectName);
    }

    private void throwIfDoesntExist(String userName, String projectName) throws ProjectDoesntExistException {
        if (!this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectDoesntExistException(userName, projectName);
        }
    }

    private Map<String, List<Annotation>> mapBoxes2Annotations(
            String userName,
            String projectName,
            Map<String, List<Bbox>> boxes) {
        var result = new HashMap<String, List<Annotation>>();
        boxes.forEach((fileName, fileBoxes) -> {
            Dimension imgDimension = this.imageRepository.getImageDimension(userName, projectName, fileName);
            var mapped = fileBoxes.stream()
                .map(box -> {
                    double xCenter = (box.xLeft() + box.width() / 2.0) / imgDimension.width;
                    double yCenter = (box.yLeft() + box.height() / 2.0) / imgDimension.height;
                    double widthNorm = (double) box.width() / imgDimension.width;
                    double heightNorm = (double) box.height() / imgDimension.height;
                    System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAA");
                    System.out.println(box.xLeft());
                    System.out.println(box.width());
                    System.out.println(box.width() / 2.0);
                    System.out.println(imgDimension.width);
                    System.out.println((double) imgDimension.width);
                    System.out.println(xCenter);

                    return new Annotation(
                        box.classIdx(),
                        xCenter,
                        yCenter,
                        widthNorm,
                        heightNorm
                    );
                })
                .toList();
            result.put(fileName, mapped);
        });
        return result;
    }

    private List<Bbox> mapAnnotations2Boxes(
            String userName,
            String projectName,
            String imageName,
            List<Annotation> annotations) {
        Dimension imgDimension = this.imageRepository.getImageDimension(userName, projectName, imageName);
        return annotations.stream()
                .map(annotation -> {
                    double boxWidth = annotation.width() * imgDimension.width;
                    double boxHeight = annotation.height() * imgDimension.height;
                    double xLeft = (annotation.xCenter() * (double) imgDimension.width) - (boxWidth / 2.0);
                    double yLeft = (annotation.yCenter() * (double) imgDimension.height) - (boxHeight / 2.0);
                    System.out.println("BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB");
                    System.out.println(annotation.xCenter());
                    System.out.println(imgDimension.width);
                    System.out.println((double) imgDimension.width);
                    System.out.println(boxWidth);
                    System.out.println(boxWidth / 2.0);
                    return new Bbox(
                            annotation.classIdx(),
                            (int) Math.round(xLeft),
                            (int) Math.round(yLeft),
                            (int) Math.round(boxWidth),
                            (int) Math.round(boxHeight)
                    );
                })
                .toList();
    }
}
