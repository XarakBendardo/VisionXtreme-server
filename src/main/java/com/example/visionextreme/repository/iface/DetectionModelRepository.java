package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.DetectionModelTrainingResults;

public interface DetectionModelRepository {
    boolean hasModelBeenTrained(String userName, String projectName);
    DetectionModelTrainingResults getDetectionModelTrainingResults(String userName, String projectName);
}
