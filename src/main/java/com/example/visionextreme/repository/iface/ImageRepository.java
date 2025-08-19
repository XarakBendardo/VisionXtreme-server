package com.example.visionextreme.repository.iface;

import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.List;

public interface ImageRepository {
    void saveImages(String userName, String projectName, List<MultipartFile> images);
    void deleteImages(String userName, String projectName);
    List<String> getImageNameList(String userName, String projectName);
    boolean imgExist(String userName, String projectName, String imageName);
    byte[] getImage(String userName, String projectName, String imageName);
    Dimension getImageDimension(String userName, String projectName, String imageName);
}
