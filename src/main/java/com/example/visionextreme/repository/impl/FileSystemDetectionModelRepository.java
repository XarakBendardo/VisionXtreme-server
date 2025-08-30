package com.example.visionextreme.repository.impl;

import com.example.visionextreme.dto.domain.DetectionModelTrainingResults;
import com.example.visionextreme.repository.iface.DetectionModelRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Repository
public class FileSystemDetectionModelRepository implements DetectionModelRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemDetectionModelRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public boolean hasModelBeenTrained(String userName, String projectName) {
        return Files.exists(this.fileSystemUtil.getDetectionModelTrainingResultDir(userName, projectName));
    }

    @Override
    public DetectionModelTrainingResults getDetectionModelTrainingResults(String userName, String projectName) {
        Path resultsDir = this.fileSystemUtil.getDetectionModelTrainingResultDir(userName, projectName);
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(resultsDir, "train_batch*.jpg")) {
            var batchImages = new ArrayList<byte[]>();
            for (Path path : stream) {
                byte[] bytes = Files.readAllBytes(path);
                batchImages.add(bytes);
            }
            byte[] resultsImg = Files.readAllBytes(resultsDir.resolve("results.png"));
            byte[] labelsImg = Files.readAllBytes(resultsDir.resolve("labels.jpg"));
            byte[] confusionMatrixImg = Files.readAllBytes(resultsDir.resolve("confusion_matrix.png"));
            return new DetectionModelTrainingResults(resultsImg, labelsImg, confusionMatrixImg, batchImages);
        } catch (IOException e) {
            throw new RuntimeException("Error occurred when reading training results: " + e.getMessage());
        }
    }

    @Override
    public void streamTrainingResultsDirectoryZip(String userName, String projectName, ZipOutputStream zipOut) {
        Path resultsDir = this.fileSystemUtil.getDetectionModelTrainingResultDir(userName, projectName);
        try(Stream<Path> stream = Files.walk(resultsDir)) {
            stream
                .filter(path -> !Files.isDirectory(path))
                .forEach(path -> {
                    ZipEntry zipEntry = new ZipEntry(resultsDir.relativize(path).toString());
                    try (InputStream inputStream = Files.newInputStream(path)) {
                        zipOut.putNextEntry(zipEntry);
                        inputStream.transferTo(zipOut);
                        zipOut.closeEntry();
                    } catch (IOException e) {
                        throw new RuntimeException("Error when streaming zip directory: " + e.getMessage());
                    }
                });
        }
        catch (IOException e) {
            throw new RuntimeException("Error when streaming zip directory: " + e.getMessage());
        }
    }
}
