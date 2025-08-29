package com.example.visionextreme.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProjectConfig {
    private String trainImagesPath;
    private String valImagesPath;
    private List<String> classes;

    public ProjectConfig(String trainImagesPath) {
        this(trainImagesPath, trainImagesPath, new ArrayList<>());
    }

    public ProjectConfig(String trainImagesPath, List<String> classes) {
        this(trainImagesPath, trainImagesPath, classes);
    }
}
