package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.Project;
import com.example.visionextreme.dto.domain.ProjectConfig;
import com.example.visionextreme.repository.iface.ProjectRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
        var projectDir = this.fileSystemUtil.getProjectDir(userName, projectName);
        var imgDir = projectDir.resolve("images");
        var configFilePath = projectDir.resolve("config.yaml");
        try {
            Files.createDirectories(imgDir);
            Files.createDirectories(projectDir.resolve("labels"));
            Files.createFile(configFilePath);
            this.fileSystemUtil.saveProjectConfig(new ProjectConfig(imgDir.toString()), configFilePath);
            return new Project(projectName, userName);
        } catch (IOException e) {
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
}
