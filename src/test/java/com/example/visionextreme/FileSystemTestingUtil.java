package com.example.visionextreme;

import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;

public class FileSystemTestingUtil {
    public void configureFileSystemUtilWithTempDir(FileSystemUtil fileSystemUtil, Path tmpDir) {
        ReflectionTestUtils.setField(fileSystemUtil, "projectsStorageDir", getSubdir(tmpDir, "projects"));
        ReflectionTestUtils.setField(fileSystemUtil, "usersStorageDir", getSubdir(tmpDir,"users"));
        ReflectionTestUtils.setField(fileSystemUtil, "modelStorageDir", getSubdir(tmpDir,"models"));
        ReflectionTestUtils.setField(fileSystemUtil, "scriptsDir", getSubdir(tmpDir,"scripts"));

        try {
            Files.createDirectories(Path.of(getSubdir(tmpDir, "projects")));
            Files.createDirectories(Path.of(getSubdir(tmpDir, "users")));
            Files.createDirectories(Path.of(getSubdir(tmpDir, "models")));
            Files.createDirectories(Path.of(getSubdir(tmpDir, "scripts")));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create temp directories", e);
        }
    }

    private String getSubdir(Path tmpDir, String subdir) {
        return tmpDir.resolve(subdir).toString();
    }
}
