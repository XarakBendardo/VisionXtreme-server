package com.example.visionextreme.runner.iface;

public interface VLModelRunner {
    void runModel(String userName, String projectName);
    boolean isModelRunning(String userName, String projectName);
}
