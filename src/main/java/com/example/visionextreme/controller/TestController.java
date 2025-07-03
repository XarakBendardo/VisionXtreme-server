package com.example.visionextreme.controller;

import com.example.visionextreme.dto.SuccessResponseBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@RestController
@RequestMapping("/api/test")
public class TestController {
    @GetMapping("/hello")
    public String hello() {
        return "Hello from server!";
    }

    @PostMapping("/upload")
    public ResponseEntity<SuccessResponseBody> handleFileUpload(@RequestParam("files") List<MultipartFile> files) {
        for (MultipartFile file : files) {
            try {
                Path target = Paths.get("/etc/vision-xtreme/storage/projects/uploads").resolve(file.getOriginalFilename());
                Files.createDirectories(target.getParent());
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unexpected error occurred when uploading file: " + file.getOriginalFilename()
                );
            }
        }
        return ResponseEntity.ok(new SuccessResponseBody("Files uploaded successfully."));
    }
}
