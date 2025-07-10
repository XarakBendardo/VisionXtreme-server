package com.example.visionextreme.validator.impl;

import com.example.visionextreme.validator.iface.UploadImageValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Component
public class FileSystemUploadImageValidator implements UploadImageValidator {
    private Optional<String> cause;

    @Value("${storage.directory.tmp}")
    private String tmpDir;

    @Override
    public boolean isValid(List<MultipartFile> images) {
        this.cause = Optional.empty();

        // Ensure each is an image
        var invalid = images.stream()
                .filter(f -> {
                    var type = f.getContentType();
                    return type == null
                            || !(type.equalsIgnoreCase("image/jpeg") || type.equalsIgnoreCase("image/png"));
                })
                .findAny();

        if (invalid.isPresent()) {
            this.cause = Optional.of(
                    String.format("File '%s' is not a valid image.", invalid.get().getOriginalFilename())
            );
            return false;
        }

        // Check for malicious paths
        for (MultipartFile image : images) {
            var path = Paths.get(this.tmpDir).resolve(image.getOriginalFilename()).normalize();
            System.out.println(path);
            if (!path.startsWith(this.tmpDir)) {
                this.cause = Optional.of(
                        String.format("Invalid path provided for image '%s'.", image.getOriginalFilename())
                );
                return false;
            }
        }

        return true;
    }

    @Override
    public String getCause() {
        return this.cause.orElseThrow();
    }
}
