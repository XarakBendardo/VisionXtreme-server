package com.example.visionextreme.util;

import org.apache.tomcat.util.http.fileupload.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class FileSystemUtil {
    @Value("${storage.directory.projects}")
    private String projectsStorageDir;

    @Value("${storage.directory.users}")
    private String usersStorageDir;

    public final Path getUserProjectsDir(String userName) {
        return Paths.get(this.projectsStorageDir).resolve(userName);
    }

    public final Path getProjectDir(String userName, String projectName) {
        return this.getUserProjectsDir(userName).resolve(projectName);
    }

    public final Path getProjectImagesDir(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("images");
    }

    public final Path getProjectLabelsDir(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("labels");
    }

    public Path getUserPath(String username) {
        return Paths.get(this.usersStorageDir).resolve(username);
    }

    public void clearDirectory(Path path) {
        try {
            FileUtils.deleteDirectory(new File(path.toString()));
            Files.createDirectory(path);
        }
        catch (IOException e) {
            throw new RuntimeException(
                    "Error when deleting directory: '" + path + "'. Error message: " + e.getMessage()
            );
        }
    }
}
