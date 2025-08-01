package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.Annotation;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AnnotationRepository {
    void initAnnotationsForImages(String userName, String projectName, List<MultipartFile> images);
    void updateAnnotations(String userName, String projectName, Map<String, List<Annotation>> updateAnnotationsInfo);
    void deleteAnnotations(String userName, String projectName);
    void updateLabels(String userName, String projectName, List<String> labels);
    List<String> getProjectLabels(String userName, String projectName);
    List<Annotation> getImageAnnotations(String userName, String projectName, String imageName);
}
