package com.example.visionextreme.util;

import com.example.visionextreme.dto.domain.AnnotationYoloFormat;
import com.example.visionextreme.dto.domain.ProjectConfig;
import org.apache.tomcat.util.http.fileupload.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class FileSystemUtil {

    @Value("${storage.directory.projects}")
    private String projectsStorageDir;

    @Value("${storage.directory.users}")
    private String usersStorageDir;

    @Value("${storage.directory.models}")
    private String modelStorageDir;

    @Value("${storage.models.default.model.vision-language}")
    private String defaultVlModelPath;

    @Value("${storage.models.default.model.detection}")
    private String defaultDetectionModelPath;

    @Value("${scripts.directory.root}")
    private String scriptsDir;

    public enum LockReason {
        VL_MODEL_RUNNING, DETECTION_MODEL_TRAINING
    }

    public Path getProjectsStorageDir() {
        return Paths.get(this.projectsStorageDir);
    }

    public final Path getUserProjectsDir(String userName) {
        return Paths.get(this.projectsStorageDir).resolve(userName);
    }

    public final Path getProjectDir(String userName, String projectName) {
        return this.getUserProjectsDir(userName).resolve(projectName);
    }

    public final Path getProjectImagesDir(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("images");
    }

    public final Path getProjectAnnotationsDir(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("labels");
    }

    public final Path getProjectConfigFilePath(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("config.yaml");
    }

    public final Path getProjectImageNameCacheFile(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("imgNames.txt");
    }

    public Path getUserPath(String username) {
        return Paths.get(this.usersStorageDir).resolve(username);
    }

    public Path getDefaultVlModelPath() {
        return Paths.get(this.defaultVlModelPath);
    }

    public Path getDefaultDetectionModelPath() {
        return Paths.get(this.defaultDetectionModelPath);
    }

    public Path getScriptsDir() {
        return Paths.get(this.scriptsDir);
    }

    public Path getDetectionModelTrainingResultDir(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve("runs").resolve("train");
    }

    private Path getProjectLockFilePath(String userName, String projectName) {
        return this.getProjectDir(userName, projectName).resolve(".lock");
    }

    public boolean lockProjectDirectory(String userName, String projectName, LockReason reason) {
        Path lockFilePath = this.getProjectLockFilePath(userName, projectName);
        try {
            Files.createFile(lockFilePath);
            Files.writeString(lockFilePath, reason.name());
            return true;
        }
        catch (FileAlreadyExistsException e) {
            return false;
        }
        catch (IOException e) {
            try {
                Files.delete(lockFilePath);
            }
            catch (IOException ex) {
                throw new RuntimeException(
                        "Failed to delete .lock file after unsuccessful directory locking." + ex.getMessage()
                );
            }
            throw new RuntimeException("Error occurred when trying to lock directory: " + e.getMessage());
        }
    }

    public void unlockProjectDirectory(String userName, String projectName) {
        try {
            Files.delete(this.getProjectDir(userName, projectName).resolve(".lock"));
        }
        catch (IOException e) {
            throw new RuntimeException("Error occurred when trying to unlock directory: " + e.getMessage());
        }
    }

    public boolean isProjectDirectoryLocked(String userName, String projectName) {
        return Files.exists(this.getProjectDir(userName, projectName).resolve(".lock"));
    }

    public LockReason getDirectoryLockReason(String userName, String projectName) {
        if (this.isProjectDirectoryLocked(userName, projectName)) {
            try {
                String reasonString = Files.readString(this.getProjectLockFilePath(userName, projectName));
                return LockReason.valueOf(reasonString);
            }
            catch (IOException e) {
                throw new RuntimeException(
                        "An error occurred when trying to read directory lock reason: " + e.getMessage()
                );
            }
        }
        return null;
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

    public void streamDirectoryZip(Path directoryPath, ZipOutputStream zipOut) {
        try(Stream<Path> stream = Files.walk(directoryPath)) {
            stream
                    .filter(path -> !Files.isDirectory(path))
                    .forEach(path -> {
                        System.out.println(path);
                        ZipEntry zipEntry = new ZipEntry(directoryPath.relativize(path).toString());
                        try (InputStream inputStream = Files.newInputStream(path)) {
                            zipOut.putNextEntry(zipEntry);
                            inputStream.transferTo(zipOut);
                            zipOut.closeEntry();
                        } catch (IOException e) {
                            throw new RuntimeException("Error when adding file " + path + " to zip: " + e.getMessage());
                        }
                    });
        }
        catch (IOException e) {
            throw new RuntimeException("Error when streaming zip directory: " + e.getMessage());
        }
    }

    public void saveProjectConfig(ProjectConfig config, String userName, String projectName) {
        Path configFilePath = this.getProjectConfigFilePath(userName, projectName);
        List<String> lines = new ArrayList<>();
        lines.add(String.format("train: %s", config.getTrainImagesPath()));
        lines.add(String.format("val: %s", config.getTrainImagesPath()));
        lines.add("names:");
        for (int i = 0; i < config.getClasses().size(); ++i) {
            lines.add(String.format("  %d: %s", i, config.getClasses().get(i)));
        }
        try {
            Files.write(
                    configFilePath,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        }
        catch (IOException e) {
            throw new RuntimeException("Error occurred when saving config file: " + e.getMessage());
        }
    }

    public ProjectConfig readProjectConfig(String userName, String projectName) {
        Path configFilePath = this.getProjectConfigFilePath(userName, projectName);
        List<String> lines;
        try {
            lines = Files.readAllLines(configFilePath, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            throw new RuntimeException("Error occurred when reading config file: " + e.getMessage());
        }
        String trainImagesPath = lines.get(0).substring("train: ".length() - 1);
        List<String> labelNames = new ArrayList<>();
        int classMapBeginIndex = lines.stream()
                .filter(line -> line.startsWith("names:"))
                .findFirst()
                .map(lines::indexOf)
                .orElse(-1);
        if (classMapBeginIndex != -1) {
            for (int i = classMapBeginIndex + 1; i < lines.size(); ++ i) {
                labelNames.add(lines.get(i).split(": ")[1]);
            }
        }
        return new ProjectConfig(trainImagesPath, labelNames);
    }

    public List<AnnotationYoloFormat> readImageAnnotations(String userName, String projectName, String annotationFileName) {
        Path labelsFilePath = this.getProjectAnnotationsDir(userName, projectName).resolve(annotationFileName);
        try {
            return Files.readAllLines(labelsFilePath, StandardCharsets.UTF_8)
                    .stream()
                    .map(this::parseAnnotation)
                    .filter(Objects::nonNull)
                    .toList();
        }
        catch (IOException e) {
            throw new RuntimeException("Error occurred when reading image labels file: " + e.getMessage());
        }
    }

    public AnnotationYoloFormat parseAnnotation(String annotationStr) {
        String[] parts = annotationStr.split(" ");
        try {
            int classIdx = Integer.parseInt(parts[0]);
            double xCenter = Double.parseDouble(parts[1]);
            double yCenter = Double.parseDouble(parts[2]);
            double width = Double.parseDouble(parts[3]);
            double height = Double.parseDouble(parts[4]);
            return new AnnotationYoloFormat(classIdx, xCenter, yCenter, width, height);
        }
        catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            return null;
        }
    }
}
