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
        try {
            Files.createDirectories(imgDir);
            Files.createDirectories(projectDir.resolve("labels"));
            this.fileSystemUtil.saveProjectConfig(new ProjectConfig(imgDir.toString()), userName, projectName);
            Files.createFile(this.fileSystemUtil.getProjectImageNameCacheFile(userName, projectName));
            return new Project(projectName, userName);
        } catch (IOException e) {
            throw new RuntimeException(e);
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
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteProject(String userName, String projectName) {
        Path projectDir = this.fileSystemUtil.getProjectDir(userName, projectName);
        try {
            this.fileSystemUtil.clearDirectory(projectDir);
            Files.delete(projectDir);
        }
        catch (IOException e) {
            throw new RuntimeException("Error occurred when deleting project directory: " + e.getMessage());
        }
    }
}
