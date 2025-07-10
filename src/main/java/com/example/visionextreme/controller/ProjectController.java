package com.example.visionextreme.controller;

import com.example.visionextreme.dto.FileUploadInfo;
import com.example.visionextreme.dto.Project;
import com.example.visionextreme.dto.SuccessResponseBody;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    private final JwtUtil jwtUtil;
    private final ProjectService projectService;

    @Value("${app.multipart.max-file-count}")
    private int maxMultipartFileCount;

    @Value("${app.multipart.max-request-size}")
    private int maxRequestBodySizeMb;

    @Value("${app.multipart.max-file-size}")
    private int maxFileSizeMb;

    public ProjectController(JwtUtil jwtUtil, ProjectService projectService) {
        this.jwtUtil = jwtUtil;
        this.projectService = projectService;
    }

    @GetMapping("/get-all")
    public ResponseEntity<List<String>> getUserProjectList(@RequestHeader("Authorization") String authorizationHeader) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        return ResponseEntity.ok(this.projectService.getUserProjectList(userName));
    }

    @PostMapping("/create")
    public ResponseEntity<Project> createProject(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody Map<String, String> body) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        String projectName = body.get("name");
        try {
            return new ResponseEntity<>(
                    this.projectService.createProject(userName, projectName),
                    HttpStatus.CREATED
            );
        }
        catch (ProjectService.ProjectAlreadyExistsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping("/file-upload-info")
    public ResponseEntity<FileUploadInfo> getFileUploadInfo() {
        int megabytes2bytes = 1048576;
        return ResponseEntity.ok(
                new FileUploadInfo(
                        this.maxMultipartFileCount,
                        this.maxRequestBodySizeMb * megabytes2bytes,
                        this.maxFileSizeMb * megabytes2bytes
                )
        );
    }

    @PostMapping("/upload-images-chunk/{projectName}")
    public ResponseEntity<String> uploadImagesChunk(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestParam("images") List<MultipartFile> images) {
        System.out.println("AAAAAAAAAAAAAAAAAA");
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        var notValid = this.findAnyNotValid(images);
        if (notValid.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File '" + notValid.get().getOriginalFilename() + "' is not a valid image."
            );
        }
        try {
            this.projectService.uploadImageChunk(userName, projectName, images, 0);
        }
        catch (ProjectService.ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesnt exist."
            );
        }
        return ResponseEntity.ok("Ok.");
    }

    private Optional<MultipartFile> findAnyNotValid(List<MultipartFile> images) {
        return images.stream()
                .filter(f -> {
                    var type = f.getContentType();
                    return type == null
                            || !(type.equalsIgnoreCase("image/jpeg") || type.equalsIgnoreCase("image/png"));
                })
                .findAny();
    }

    @PostMapping("/upload-images")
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
