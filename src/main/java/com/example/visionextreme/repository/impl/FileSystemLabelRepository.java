package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.Label;
import com.example.visionextreme.repository.iface.LabelRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;

@Repository
public class FileSystemLabelRepository implements LabelRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemLabelRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void initLabelsForImages(String userName, String projectName, List<MultipartFile> images) {
        var labelsDir = this.fileSystemUtil.getProjectLabelsDir(userName, projectName);
        for (var img : images) {
            var labelFileName = this.getLabelFileName(img.getOriginalFilename());
            var labelFilePath = labelsDir.resolve(labelFileName).normalize();
            try {
                Files.createDirectories(labelFilePath.getParent());
                Files.createFile(labelFilePath);
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void updateLabels(String userName, String projectName, Map<String, List<Label>> updateLabelsInfo) {
        var labelsDir = this.fileSystemUtil.getProjectLabelsDir(userName, projectName);
        updateLabelsInfo.forEach((imgFileName, imgLabels) -> {
            var labelFilePath = labelsDir.resolve(this.getLabelFileName(imgFileName));
            var lines = imgLabels.stream()
                    .map(Label::toString)
                    .toList();
            try {
                Files.write(labelFilePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void deleteLabels(String userName, String projectName) {
        var projectLabelsDir = this.fileSystemUtil.getProjectLabelsDir(userName, projectName);
        this.fileSystemUtil.clearDirectory(projectLabelsDir);
    }

    private String getLabelFileName(String imgFileName) {
        int splitIdx = imgFileName.lastIndexOf('.');
        return imgFileName.substring(0, splitIdx) + ".txt";
    }
}
