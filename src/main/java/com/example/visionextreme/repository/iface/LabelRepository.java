package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.Label;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface LabelRepository {
    void initLabelsForImages(String userName, String projectName, List<MultipartFile> images);
    void updateLabels(String userName, String projectName, Map<String, List<Label>> updateLabelsInfo);
    void deleteLabels(String userName, String projectName);
    void updateProjectLabels(String username, String projectName, List<String> labels);
}
