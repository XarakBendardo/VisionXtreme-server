package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.AnnotationYoloFormat;
import com.example.visionextreme.dto.network.LabelsUpdateInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.zip.ZipOutputStream;

public interface AnnotationRepository {
    void initAnnotationsForImages(String userName, String projectName, List<MultipartFile> images);
    void updateAnnotations(String userName, String projectName, Map<String, List<AnnotationYoloFormat>> updateAnnotationsInfo);
    void deleteAnnotations(String userName, String projectName);
    void updateLabels(String userName, String projectName, LabelsUpdateInfo updateLabelsInfo);
    List<String> getProjectLabels(String userName, String projectName);
    List<AnnotationYoloFormat> getImageAnnotations(String userName, String projectName, String imageName);
    void streamAnnotationsDirectoryZip(String userName, String projectName, ZipOutputStream zipOut);
}
