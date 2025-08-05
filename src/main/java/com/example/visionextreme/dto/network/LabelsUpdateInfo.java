package com.example.visionextreme.dto.network;

import java.util.List;
import java.util.Map;

public record LabelsUpdateInfo(Map<String, String> labelsMapping, List<String> newLabels, List<String> deletedLabels) {}
