package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.AnnotationYoloFormat;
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
import java.util.zip.ZipOutputStream;

@Repository
public class FileSystemAnnotationRepository implements AnnotationRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemAnnotationRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void initAnnotationsForImages(String userName, String projectName, List<MultipartFile> images) {
        var annotationsDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        for (MultipartFile img : images) {
            String annotationFileName = this.getAnnotationFileName(img.getOriginalFilename());
            Path annotationFilePath = annotationsDir.resolve(annotationFileName).normalize();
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
    public void updateAnnotations(String userName, String projectName, Map<String, List<AnnotationYoloFormat>> updateAnnotationsInfo) {
        Path annotationsDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        updateAnnotationsInfo.forEach((imgFileName, imgAnnotations) -> {
            Path annotationFilePath = annotationsDir.resolve(this.getAnnotationFileName(imgFileName));
            List<String> lines = imgAnnotations.stream()
                    .map(AnnotationYoloFormat::toString)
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
        Path projectAnnotationDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        this.fileSystemUtil.clearDirectory(projectAnnotationDir);
    }

    @Override
    public void updateLabels(String username, String projectName, LabelsUpdateInfo updateLabelsInfo) {
        ProjectConfig config = this.fileSystemUtil.readProjectConfig(username, projectName);
        List<String> oldLabels = config.getClasses();
        List<String> newLabels = this.getNewLabels(oldLabels, updateLabelsInfo);
        List<Path> annotationFilePaths = this.getAllAnnotationFilePaths(username, projectName);
        annotationFilePaths.forEach(filePath -> this.updateAnnotationInFile(filePath, newLabels, oldLabels));
        config.setClasses(newLabels);
        this.fileSystemUtil.saveProjectConfig(config, username, projectName);
    }

    @Override
    public List<String> getProjectLabels(String username, String projectName) {
        return this.fileSystemUtil
                .readProjectConfig(username, projectName)
                .getClasses();
    }

    @Override
    public List<AnnotationYoloFormat> getImageAnnotations(String userName, String projectName, String imageName) {
        return this.fileSystemUtil.readImageAnnotations(userName, projectName, this.getAnnotationFileName(imageName));
    }

    @Override
    public void streamAnnotationsDirectoryZip(String userName, String projectName, ZipOutputStream zipOut) {
        Path annotationsDir = this.fileSystemUtil.getProjectAnnotationsDir(userName, projectName);
        System.out.println(annotationsDir);
        this.fileSystemUtil.streamDirectoryZip(annotationsDir, zipOut);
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

    private void updateAnnotationInFile(Path filePath, List<String> newLabels, List<String> oldLabels) {
        try {
            List<String> oldLines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<String> newLines = oldLines.stream()
                    .map(this.fileSystemUtil::parseAnnotation)
                    .filter(annotationYoloFormat -> newLabels.contains(oldLabels.get(annotationYoloFormat.classIdx())))
                    .map(annotationYoloFormat -> new AnnotationYoloFormat(
                            newLabels.indexOf(oldLabels.get(annotationYoloFormat.classIdx())),
                            annotationYoloFormat.xCenter(),
                            annotationYoloFormat.yCenter(),
                            annotationYoloFormat.width(),
                            annotationYoloFormat.height()
                    ).toString())
                    .toList();
            Files.write(
                    filePath,
                    newLines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        }
        catch (IOException e) {
            throw new RuntimeException("Error when reading annotation file: " + e.getMessage());
        }
    }
}
