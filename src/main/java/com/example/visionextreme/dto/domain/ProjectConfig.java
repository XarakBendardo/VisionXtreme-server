package com.example.visionextreme.dto.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProjectConfig {
    private String trainImagesPath;
    private Map<Integer, String> classes;

    public ProjectConfig(String trainImagesPath) {
        this(trainImagesPath, Map.of());
    }
}
