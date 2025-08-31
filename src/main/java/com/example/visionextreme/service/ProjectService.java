package com.example.visionextreme.service;

import com.example.visionextreme.dto.domain.*;
import com.example.visionextreme.dto.network.LabelsUpdateInfo;
import com.example.visionextreme.exception.image.ImageDoesntExistException;
import com.example.visionextreme.exception.model.ModelHasntBeenTrainedException;
import com.example.visionextreme.exception.project.InvalidProjectNameException;
import com.example.visionextreme.exception.project.ProjectAlreadyExistsException;
import com.example.visionextreme.exception.project.ProjectDoesntExistException;
import com.example.visionextreme.exception.user.UserDoesntExistException;
import com.example.visionextreme.repository.iface.*;
import com.example.visionextreme.runner.iface.ModelRunner;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipOutputStream;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ImageRepository imageRepository;
    private final AnnotationRepository annotationRepository;
    private final UserRepository userRepository;
    private final DetectionModelRepository detectionModelRepository;
    private final ModelRunner modelRunner;

    public ProjectService(
            ProjectRepository projectRepository,
            ImageRepository imageRepository,
            AnnotationRepository annotationRepository,
            UserRepository userRepository, DetectionModelRepository detectionModelRepository, ModelRunner modelRunner) {
        this.projectRepository = projectRepository;
        this.imageRepository = imageRepository;
        this.annotationRepository = annotationRepository;
        this.userRepository = userRepository;
        this.detectionModelRepository = detectionModelRepository;
        this.modelRunner = modelRunner;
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

    public void deleteProject(String userName, String projectName) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.projectRepository.deleteProject(userName, projectName);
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
            Map<String, List<AnnotationStandardFormat>> updateAnnotationsInfo) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        Map<String, List<AnnotationYoloFormat>> updateAnnotationsInfoMapped = this.mapBoxes2Annotations(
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

    public List<AnnotationStandardFormat> getImageAnnotations(
            String userName,
            String projectName,
            String imageName) throws ProjectDoesntExistException, ImageDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        if (!this.imageRepository.imgExist(userName, projectName, imageName)) {
            throw new ImageDoesntExistException(userName, projectName, imageName);
        }
        List<AnnotationYoloFormat> annotationYoloFormats = this.annotationRepository.getImageAnnotations(userName, projectName, imageName);
        return this.mapAnnotations2Boxes(userName, projectName, imageName, annotationYoloFormats);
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
        this.modelRunner.runVisionLanguageModel(userName, projectName);
    }

    public ProjectStatusInfo getProjectStatusInfo(
            String userName,
            String projectName) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        return new ProjectStatusInfo(
                this.modelRunner.isVisionLanguageModelRunning(userName, projectName),
                this.modelRunner.isDetectionModelTrainingRunning(userName, projectName)
        );
    }

    public void trainDetectionModel(
            String userName,
            String projectName,
            TrainingInfo trainingInfo) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.modelRunner.trainDetectionModel(userName, projectName, trainingInfo);
    }

    public DetectionModelTrainingResults getDetectionModelTrainingResults(
            String userName,
            String projectName
    ) throws ProjectDoesntExistException, ModelHasntBeenTrainedException {
        throwIfDoesntExist(userName, projectName);
        if (!this.detectionModelRepository.hasModelBeenTrained(userName, projectName)) {
            throw new ModelHasntBeenTrainedException(userName, projectName);
        }
        return this.detectionModelRepository.getDetectionModelTrainingResults(userName, projectName);
    }

    public void streamTrainingResultsDirectoryZip(
            String userName,
            String projectName,
            ZipOutputStream zipOut
    ) throws ProjectDoesntExistException, ModelHasntBeenTrainedException {
        throwIfDoesntExist(userName, projectName);
        if (!this.detectionModelRepository.hasModelBeenTrained(userName, projectName)) {
            throw new ModelHasntBeenTrainedException(userName, projectName);
        }
        this.detectionModelRepository.streamTrainingResultsDirectoryZip(userName, projectName, zipOut);
    }

    public void streamAnnotationsDirectoryZip(
            String userName,
            String projectName,
            ZipOutputStream zipOut
    ) throws ProjectDoesntExistException {
        throwIfDoesntExist(userName, projectName);
        this.annotationRepository.streamAnnotationsDirectoryZip(userName, projectName, zipOut);
    }

    private void throwIfDoesntExist(String userName, String projectName) throws ProjectDoesntExistException {
        if (!this.projectRepository.projectExists(userName, projectName)) {
            throw new ProjectDoesntExistException(userName, projectName);
        }
    }

    private Map<String, List<AnnotationYoloFormat>> mapBoxes2Annotations(
            String userName,
            String projectName,
            Map<String, List<AnnotationStandardFormat>> boxes) {
        var result = new HashMap<String, List<AnnotationYoloFormat>>();
        boxes.forEach((fileName, fileBoxes) -> {
            Dimension imgDimension = this.imageRepository.getImageDimension(userName, projectName, fileName);
            var mapped = fileBoxes.stream()
                .map(box -> {
                    double xCenter = (box.xLeft() + box.width() / 2.0) / imgDimension.width;
                    double yCenter = (box.yLeft() + box.height() / 2.0) / imgDimension.height;
                    double widthNorm = (double) box.width() / imgDimension.width;
                    double heightNorm = (double) box.height() / imgDimension.height;

                    return new AnnotationYoloFormat(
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

    private List<AnnotationStandardFormat> mapAnnotations2Boxes(
            String userName,
            String projectName,
            String imageName,
            List<AnnotationYoloFormat> annotationYoloFormats) {
        Dimension imgDimension = this.imageRepository.getImageDimension(userName, projectName, imageName);
        return annotationYoloFormats.stream()
                .map(annotationYoloFormat -> {
                    double boxWidth = annotationYoloFormat.width() * imgDimension.width;
                    double boxHeight = annotationYoloFormat.height() * imgDimension.height;
                    double xLeft = (annotationYoloFormat.xCenter() * (double) imgDimension.width) - (boxWidth / 2.0);
                    double yLeft = (annotationYoloFormat.yCenter() * (double) imgDimension.height) - (boxHeight / 2.0);
                    return new AnnotationStandardFormat(
                            annotationYoloFormat.classIdx(),
                            (int) Math.round(xLeft),
                            (int) Math.round(yLeft),
                            (int) Math.round(boxWidth),
                            (int) Math.round(boxHeight)
                    );
                })
                .toList();
    }
}
