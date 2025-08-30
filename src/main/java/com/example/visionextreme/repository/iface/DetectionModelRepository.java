package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.DetectionModelTrainingResults;

import java.util.zip.ZipOutputStream;

public interface DetectionModelRepository {
    boolean hasModelBeenTrained(String userName, String projectName);
    DetectionModelTrainingResults getDetectionModelTrainingResults(String userName, String projectName);
    void streamTrainingResultsDirectoryZip(String userName, String projectName, ZipOutputStream zipOut);
}
