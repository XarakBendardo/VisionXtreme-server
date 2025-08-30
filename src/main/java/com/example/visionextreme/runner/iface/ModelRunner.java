package com.example.visionextreme.runner.iface;

import com.example.visionextreme.dto.domain.TrainingInfo;

public interface ModelRunner {
    void runVisionLanguageModel(String userName, String projectName);
    boolean isVisionLanguageModelRunning(String userName, String projectName);
    void trainDetectionModel(String userName, String projectName, TrainingInfo trainingInfo);
    boolean isDetectionModelTrainingRunning(String userName, String projectName);
}
