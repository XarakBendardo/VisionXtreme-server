package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class FileSystemProjectRepository implements ProjectRepository {
    @Value("${storage.directory.projects}")
    private String projectsStorageDir;

    @Override
    public boolean projectExists(String projectName) {
        return false;
    }

    @Override
    public void createProject(String projectName) {

    }

    @Override
    public void createUserProjectsDir(String userName) {
        var path = this.getUserProjectDir(userName);
        try {
            Files.createDirectory(path);
        }
        catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<String> getUserProjectList(String userName) {
        var path = this.getUserProjectDir(userName);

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

    private Path getUserProjectDir(String userName) {
        return Paths.get(this.projectsStorageDir + "/" + userName);
    }
}
