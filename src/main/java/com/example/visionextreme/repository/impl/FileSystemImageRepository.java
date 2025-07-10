package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.ImageRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.apache.tomcat.util.http.fileupload.FileUtils;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Repository
public class FileSystemImageRepository implements ImageRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemImageRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void saveImages(String userName, String projectName, List<MultipartFile> images) {
        var projectDir = this.fileSystemUtil.getProjectDir(userName, projectName);
        for (MultipartFile image : images) {
            var imagePath = projectDir.resolve(image.getOriginalFilename()).normalize();
            try {
                Files.createDirectories(imagePath.getParent());
                Files.copy(
                        image.getInputStream(),
                        imagePath,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException e) {
                throw new RuntimeException(
                        "Error when saving image: " + image.getOriginalFilename() + ". Error message: " + e.getMessage()
                );
            }
        }
    }

    @Override
    public void deleteImages(String userName, String projectName) {
        var projectDir =  this.fileSystemUtil.getProjectDir(userName, projectName);
        try {
            FileUtils.deleteDirectory(new File(projectDir.toString()));
            Files.createDirectory(projectDir);
        }
        catch (IOException e) {
            throw new RuntimeException(
                    "Error when deleting directory: '" + projectDir + "'. Error message: " + e.getMessage()
            );
        }
    }
}
