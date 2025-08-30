package com.example.visionextreme.dto.domain;

import java.util.List;

public record DetectionModelTrainingResults(
        byte[] results, byte[] labels, byte[] confusionMatrix, List<byte[]> trainBatches
) {}
