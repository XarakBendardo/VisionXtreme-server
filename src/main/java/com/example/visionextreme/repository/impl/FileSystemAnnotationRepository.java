package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.Annotation;
import com.example.visionextreme.repository.iface.AnnotationRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class FileSystemAnnotationRepository implements AnnotationRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemAnnotationRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void initAnnotationsForImages(String userName, String projectName, List<MultipartFile> images) {
        var annotationsDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        for (var img : images) {
            var annotationFileName = this.getAnnotationFileName(img.getOriginalFilename());
            var annotationFilePath = annotationsDir.resolve(annotationFileName).normalize();
            try {
                Files.createDirectories(annotationFilePath.getParent());
                Files.createFile(annotationFilePath);
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void updateAnnotations(String userName, String projectName, Map<String, List<Annotation>> updateAnnotationsInfo) {
        var annotationsDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        updateAnnotationsInfo.forEach((imgFileName, imgAnnotations) -> {
            var annotationFilePath = annotationsDir.resolve(this.getAnnotationFileName(imgFileName));
            var lines = imgAnnotations.stream()
                    .map(Annotation::toString)
                    .toList();
            try {
                Files.write(annotationFilePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void deleteAnnotations(String userName, String projectName) {
        var projectAnnotationDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        this.fileSystemUtil.clearDirectory(projectAnnotationDir);
    }

    @Override
    public void updateLabels(String username, String projectName, List<String> labels) {
        var labelsMap = labels.stream()
                .collect(Collectors.toMap(labels::indexOf, label -> label));
        try {
            var config = this.fileSystemUtil.readProjectConfig(username, projectName);
            config.setClasses(labelsMap);
            this.fileSystemUtil.saveProjectConfig(config, username, projectName);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<String> getProjectLabels(String username, String projectName) {
        try {
            return this.fileSystemUtil
                    .readProjectConfig(username, projectName)
                    .getClasses()
                    .values().stream()
                    .toList();
        }
        catch (IOException e) {
            throw new RuntimeException("Error when reading project config: " + e.getMessage());
        }
    }

    @Override
    public List<Annotation> getImageAnnotations(String userName, String projectName, String imageName) {
        return this.fileSystemUtil.readImageAnnotations(userName, projectName, this.getAnnotationFileName(imageName));
    }

    private String getAnnotationFileName(String imgFileName) {
        int splitIdx = imgFileName.lastIndexOf('.');
        return imgFileName.substring(0, splitIdx) + ".txt";
    }
}
