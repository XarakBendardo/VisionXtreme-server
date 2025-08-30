package com.example.visionextreme.dto.domain;

public record ProjectStatusInfo(
        boolean isVlModelRunning,
        boolean isDetectionModelTrainingRunning
) {}
