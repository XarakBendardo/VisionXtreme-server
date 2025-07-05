package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.Project;
import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Repository
public class FileSystemProjectRepository implements ProjectRepository {

    @Value("${storage.directory.projects}")
    private String projectsStorageDir;

    @Override
    public final boolean projectExists(String userName, String projectName) {
        var projectPath = this.getProjectDir(userName, projectName);
        System.out.println(projectPath);
        return Files.exists(projectPath);
    }

    @Override
    public final Project createProject(String userName, String projectName) {
        var path = this.getProjectDir(userName, projectName);
        try {
            Files.createDirectory(path);
            return new Project(projectName, userName);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void createUserProjectsDir(String userName) {
        var path = this.getUserProjectsDir(userName);
        try {
            Files.createDirectory(path);
        }
        catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<String> getUserProjectList(String userName) {
        var path = this.getUserProjectsDir(userName);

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

    private Path getUserProjectsDir(String userName) {
        return Paths.get(this.projectsStorageDir + "/" + userName);
    }

    private Path getProjectDir(String userName, String projectName) {
        return this.getUserProjectsDir(userName).resolve(projectName);
    }
}
