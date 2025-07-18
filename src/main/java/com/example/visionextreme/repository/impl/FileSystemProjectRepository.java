package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.Label;
import com.example.visionextreme.dto.Project;
import com.example.visionextreme.repository.iface.ProjectRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;

@Repository
public class FileSystemProjectRepository implements ProjectRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemProjectRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public final boolean projectExists(String userName, String projectName) {
        var projectPath = this.fileSystemUtil.getProjectDir(userName, projectName);
        return Files.exists(projectPath);
    }

    @Override
    public final Project createProject(String userName, String projectName) {
        var path = this.fileSystemUtil.getProjectDir(userName, projectName);
        try {
            Files.createDirectories(path.resolve("images"));
            Files.createDirectories(path.resolve("labels"));
            return new Project(projectName, userName);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void createUserProjectsDir(String userName) {
        var path = this.fileSystemUtil.getUserProjectsDir(userName);
        try {
            Files.createDirectory(path);
        }
        catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<String> getUserProjectList(String userName) {
        var path = this.fileSystemUtil.getUserProjectsDir(userName);

        try (var stream = Files.list(path)) {
            return stream
                    .filter(Files::isDirectory)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .toList();
        }
        catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void updateLabels(String userName, String projectName, Map<String, List<Label>> labels) {
        var labelsDir = this.fileSystemUtil.getProjectLabelsDir(userName, projectName);
        labels.forEach((imgFileName, imgLabels) -> {
            var labelFilePath = labelsDir.resolve(this.getLabelFileName(imgFileName));
            var lines = imgLabels.stream()
                    .map(Label::toString)
                    .toList();
            try {
                Files.createDirectories(labelFilePath.getParent());
                Files.write(labelFilePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private String getLabelFileName(String imgFileName) {
        int splitIdx = imgFileName.lastIndexOf('.');
        return imgFileName.substring(0, splitIdx) + ".txt";
    }
}
