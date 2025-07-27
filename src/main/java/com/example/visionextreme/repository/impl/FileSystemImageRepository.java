package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.ImageRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FileSystemImageRepository implements ImageRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemImageRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void saveImages(String userName, String projectName, List<MultipartFile> images) {
        Path projectImagesDir = this.fileSystemUtil.getProjectImagesDir(userName, projectName);
        List<String> fileNames = new ArrayList<>(images.size());
        for (MultipartFile image : images) {
            Path imagePath = projectImagesDir.resolve(image.getOriginalFilename()).normalize();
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
            fileNames.add(projectImagesDir.relativize(imagePath).toString());
        }
        try {
            Path cacheFile = this.fileSystemUtil.getProjectImageNameCacheFile(userName, projectName);
            Files.write(cacheFile, fileNames, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        }
        catch (IOException e) {
            throw new RuntimeException("Error when saving image name cache file: " + e.getMessage());
        }
    }

    @Override
    public void deleteImages(String userName, String projectName) {
        Path projectImagesDir = this.fileSystemUtil.getProjectImagesDir(userName, projectName);
        Path imgCacheFile = this.fileSystemUtil.getProjectImageNameCacheFile(userName, projectName);
        this.fileSystemUtil.clearDirectory(projectImagesDir);
        try {
            Files.deleteIfExists(imgCacheFile);
            Files.createFile(imgCacheFile);
        }
        catch (IOException e) {
            throw new RuntimeException("Error when recreating image name cache file: " + e.getMessage());
        }
    }

    @Override
    public List<String> getImageNameList(String userName, String projectName) {
        Path cacheFile = this.fileSystemUtil.getProjectImageNameCacheFile(userName, projectName);
        try {
            return Files.readAllLines(cacheFile, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            throw new RuntimeException("Error when reading image name cache file: " + e.getMessage());
        }
    }

    @Override
    public boolean imgExist(String userName, String projectName, String imageName) {
        Path imgDir = this.fileSystemUtil.getProjectImagesDir(userName, projectName);
        Path imgPath = imgDir
                .resolve(imageName)
                .normalize()
                .toAbsolutePath();
        return imgPath.startsWith(imgDir) && Files.exists(imgDir.resolve(imageName));
    }

    @Override
    public byte[] getImage(String userName, String projectName, String imageName) {
        Path imgPath = this.fileSystemUtil.getProjectImagesDir(userName, projectName).resolve(imageName);
        try {
            return Files.readAllBytes(imgPath);
        } catch (IOException e) {
            throw new RuntimeException("Error occurred when reading image date: " + e.getMessage());
        }
    }
}
