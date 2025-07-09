package com.example.visionextreme.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class FileSystemUtil {
    @Value("${storage.directory.projects}")
    private String projectsStorageDir;

    @Value("${storage.directory.users}")
    private String usersStorageDir;

    public final Path getUserProjectsDir(String userName) {
        return Paths.get(this.projectsStorageDir + "/" + userName);
    }

    public final Path getProjectDir(String userName, String projectName) {
        return this.getUserProjectsDir(userName).resolve(projectName);
    }

    public Path getUserPath(String username) {
        return Paths.get(this.usersStorageDir + "/" + username);
    }
}
