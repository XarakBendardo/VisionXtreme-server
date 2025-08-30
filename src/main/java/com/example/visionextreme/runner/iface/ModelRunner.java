package com.example.visionextreme.runner.iface;

public interface ModelRunner {
    void runVisionLanguageModel(String userName, String projectName);
    boolean isVisionLanguageModelRunning(String userName, String projectName);
    void trainDetectionModel(String userName, String projectName);
    boolean isDetectionModelTrainingRunning(String userName, String projectName);
}
