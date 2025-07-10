package com.example.visionextreme.validator.iface;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UploadImageValidator {
    boolean isValid(List<MultipartFile> images);
    String getCause();
}
