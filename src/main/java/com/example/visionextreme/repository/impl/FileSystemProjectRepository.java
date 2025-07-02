package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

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
    public void createUserProjectsDir(String username) {
        var path = Paths.get(this.projectsStorageDir + "/" + username);
        try {
            Files.createDirectory(path);
        }
        catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
