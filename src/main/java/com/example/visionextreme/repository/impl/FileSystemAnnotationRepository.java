package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.Annotation;
import com.example.visionextreme.dto.domain.ProjectConfig;
import com.example.visionextreme.dto.network.LabelsUpdateInfo;
import com.example.visionextreme.repository.iface.AnnotationRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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
    public void updateLabels(String username, String projectName, LabelsUpdateInfo updateLabelsInfo) {
        try {
            ProjectConfig config = this.fileSystemUtil.readProjectConfig(username, projectName);
            List<String> oldLabels = config.getClasses();
            List<String> newLabels = this.getNewLabels(oldLabels, updateLabelsInfo);
            List<Path> annotationFileNames = this.getAllAnnotationFilePaths(username, projectName);
            annotationFileNames.forEach(path -> {
                try {
                    List<String> oldLines = Files.readAllLines(path, StandardCharsets.UTF_8);
                    List<String> newLines = oldLines.stream()
                            .map(this.fileSystemUtil::parseAnnotation)
                            .filter(annotation -> newLabels.contains(oldLabels.get(annotation.classIdx())))
                            .map(annotation -> new Annotation(
                                    newLabels.indexOf(oldLabels.get(annotation.classIdx())),
                                    annotation.xCenter(),
                                    annotation.yCenter(),
                                    annotation.width(),
                                    annotation.height()
                                ).toString())
                            .toList();
                    Files.write(path, newLines, StandardCharsets.UTF_8, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
                }
                catch (IOException e) {
                    throw new RuntimeException("Error when reading annotation file: " + e.getMessage());
                }
            });
            config.setClasses(newLabels);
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
                    .getClasses();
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

    private List<Path> getAllAnnotationFilePaths(String userName, String projectName) {
        Path annotationFile = this.fileSystemUtil.getProjectImageNameCacheFile(userName, projectName);
        try {
            return Files.readAllLines(annotationFile, StandardCharsets.UTF_8).stream()
                    .map(this::getAnnotationFileName)
                    .map(fileName -> this.fileSystemUtil
                            .getProjectAnnotationsDir(userName, projectName)
                            .resolve(fileName))
                    .toList();
        }
        catch (IOException e) {
            throw new RuntimeException("Error when reading cache file: " + e.getMessage());
        }
    }

    private List<String> getNewLabels(List<String> oldLabels, LabelsUpdateInfo updateLabelsInfo) {
        Stream<String> newLabelsStream = oldLabels.stream();
        if (!updateLabelsInfo.deletedLabels().isEmpty()) {
            newLabelsStream = newLabelsStream
                    .filter(label -> !updateLabelsInfo.deletedLabels().contains(label));
        }
        if (!updateLabelsInfo.labelsMapping().isEmpty()) {
            newLabelsStream = newLabelsStream
                    .map(oldLabel -> {
                        String newLabel = updateLabelsInfo.labelsMapping().get(oldLabel);
                        if (newLabel == null) {
                            newLabel = oldLabel;
                        }
                        return newLabel;
                    });
        }
        List<String> newLabelsList = new ArrayList<>(newLabelsStream.toList());
        newLabelsList.addAll(updateLabelsInfo.newLabels());
        return newLabelsList;
    }
}
