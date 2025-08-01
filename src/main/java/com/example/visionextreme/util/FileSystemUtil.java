package com.example.visionextreme.util;

import com.example.visionextreme.dto.domain.Annotation;
import com.example.visionextreme.dto.domain.ProjectConfig;
import org.apache.tomcat.util.http.fileupload.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.introspector.PropertyUtils;
import org.yaml.snakeyaml.representer.Representer;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;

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

    public void saveProjectConfig(ProjectConfig config, String userName, String projectName) throws IOException {
        var yaml = createProjecConfigYaml();
        var configFilePath = this.getProjectConfigFilePath(userName, projectName);
        try (FileWriter writer = new FileWriter(configFilePath.toString())) {
            yaml.dump(config, writer);
        }
    }

    public ProjectConfig readProjectConfig(String userName, String projectName) throws IOException {
        var yaml = createProjecConfigYaml();
        var configFilePath = this.getProjectConfigFilePath(userName, projectName);
        try (FileReader reader = new FileReader(configFilePath.toFile())) {
            return yaml.load(reader);
        }
    }

    public List<Annotation> readImageAnnotations(String userName, String projectName, String annotationFileName) {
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

    private Yaml createProjecConfigYaml() {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        options.setWidth(10000);

        LoaderOptions loaderOptions = new LoaderOptions();

        PropertyUtils propertyUtils = new PropertyUtils();
        propertyUtils.setAllowReadOnlyProperties(true);
        propertyUtils.setSkipMissingProperties(true);

        Representer representer = new Representer(options);
        representer.setPropertyUtils(propertyUtils);
        representer.addClassTag(ProjectConfig.class, org.yaml.snakeyaml.nodes.Tag.MAP);

        Constructor constructor = new Constructor(ProjectConfig.class, loaderOptions);
        constructor.setPropertyUtils(propertyUtils);

        return new Yaml(constructor, representer, options, loaderOptions);
    }

    private Annotation parseAnnotation(String annotationStr) {
        String[] parts = annotationStr.split(" ");
        try {
            int classIdx = Integer.parseInt(parts[0]);
            double xCenter = Double.parseDouble(parts[1]);
            double yCenter = Double.parseDouble(parts[2]);
            double width = Double.parseDouble(parts[3]);
            double height = Double.parseDouble(parts[4]);
            return new Annotation(classIdx, xCenter, yCenter, width, height);
        }
        catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            return null;
        }
    }
}
