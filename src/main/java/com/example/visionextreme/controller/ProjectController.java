package com.example.visionextreme.controller;

import com.example.visionextreme.dto.domain.*;
import com.example.visionextreme.dto.network.FileUploadInfoResponse;
import com.example.visionextreme.dto.network.LabelsUpdateInfo;
import com.example.visionextreme.dto.network.SuccessResponseBody;
import com.example.visionextreme.exception.image.ImageDoesntExistException;
import com.example.visionextreme.exception.model.ModelHasntBeenTrainedException;
import com.example.visionextreme.exception.project.InvalidProjectNameException;
import com.example.visionextreme.exception.project.ProjectAlreadyExistsException;
import com.example.visionextreme.exception.project.ProjectDoesntExistException;
import com.example.visionextreme.exception.user.UserDoesntExistException;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import com.example.visionextreme.validator.iface.UploadImageValidator;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    private final JwtUtil jwtUtil;
    private final ProjectService projectService;
    private final UploadImageValidator uploadImageValidator;

    @Value("${app.multipart.max-file-count}")
    private int maxMultipartFileCount;

    @Value("${app.multipart.max-request-size}")
    private int maxRequestBodySizeMb;

    @Value("${app.multipart.max-file-size}")
    private int maxFileSizeMb;

    public ProjectController(JwtUtil jwtUtil, ProjectService projectService, UploadImageValidator uploadImageValidator) {
        this.jwtUtil = jwtUtil;
        this.projectService = projectService;
        this.uploadImageValidator = uploadImageValidator;
    }

    @GetMapping("/get-all")
    public ResponseEntity<List<String>> getUserProjectList(@RequestHeader("Authorization") String authorizationHeader) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return ResponseEntity.ok(this.projectService.getUserProjectList(userName));
        }
        catch (UserDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    e.getMessage()
            );
        }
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
        catch (ProjectAlreadyExistsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        catch (InvalidProjectNameException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/delete/{projectName}")
    public ResponseEntity<SuccessResponseBody> deleteProject(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            this.projectService.deleteProject(userName, projectName);
            return ResponseEntity.ok(
                    new SuccessResponseBody("Project successfully deleted")
            );
        } catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @GetMapping("/file-upload-info")
    public ResponseEntity<FileUploadInfoResponse> getFileUploadInfo() {
        int megabytes2bytes = 1048576;
        return ResponseEntity.ok(
                new FileUploadInfoResponse(
                        this.maxMultipartFileCount,
                        this.maxRequestBodySizeMb * megabytes2bytes,
                        this.maxFileSizeMb * megabytes2bytes
                )
        );
    }

    @PostMapping("/upload-images-chunk/{projectName}")
    public ResponseEntity<SuccessResponseBody> uploadImagesChunk(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("Chunk-Number") int chunkNumber,
            @PathVariable("projectName") String projectName,
            @RequestParam("images") List<MultipartFile> images) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        if (!this.uploadImageValidator.isValid(images)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    this.uploadImageValidator.getCause()
            );
        }
        try {
            this.projectService.uploadImageChunk(userName, projectName, images, chunkNumber);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
        return ResponseEntity.ok(new SuccessResponseBody("Ok."));
    }

    @PutMapping("/update-annotations/{projectName}")
    public ResponseEntity<SuccessResponseBody> updateAnnotations(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestBody Map<String, List<AnnotationStandardFormat>> updateAnnotationsInfo) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            this.projectService.updateAnnotations(userName, projectName, updateAnnotationsInfo);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
        return ResponseEntity.ok(new SuccessResponseBody("Ok."));
    }

    @PutMapping("/update-labels/{projectName}")
    public List<String> updateLabels(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestBody LabelsUpdateInfo labelsUpdateInfo) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            this.projectService.updateLabels(userName, projectName, labelsUpdateInfo);
            return this.projectService.getProjectLabels(userName, projectName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesnt exist."
            );
        }
    }

    @GetMapping("/get-image-name-list/{projectName}")
    public List<String> getImageNameList(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return this.projectService.getImageNameList(userName, projectName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @GetMapping("get-image/{projectName}")
    public ResponseEntity<byte[]> getImage(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestParam("imageName") String imageName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return ResponseEntity.ok(
                    this.projectService.getImage(userName, projectName, imageName)
            );
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
        catch (ImageDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Requested image doesn't exist."
            );
        }
    }

    @GetMapping("/get-image-annotations/{projectName}")
    public List<AnnotationStandardFormat> getImageAnnotations(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestParam("imageName") String imageName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return this.projectService.getImageAnnotations(userName, projectName, imageName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
        catch (ImageDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Image '%s' doesn't exist.", imageName)
            );
        }
    }

    @GetMapping("/get-project-labels/{projectName}")
    public List<String> getProjectLabels(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return this.projectService.getProjectLabels(userName, projectName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @PostMapping("/run-vl-model/{projectName}")
    public ResponseEntity<SuccessResponseBody> runVLModel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            this.projectService.runVLModel(userName, projectName);
            return ResponseEntity.ok(new SuccessResponseBody("Ok."));
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @GetMapping("/get-project-status-info/{projectName}")
    public ProjectStatusInfo getProjectStatusInfo(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return this.projectService.getProjectStatusInfo(userName, projectName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @PostMapping("/train-detection-model/{projectName}")
    public ResponseEntity<SuccessResponseBody> trainDetectionModel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            @RequestBody TrainingInfo trainingInfo) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            this.projectService.trainDetectionModel(userName, projectName, trainingInfo);
            return ResponseEntity.ok(new SuccessResponseBody("Ok."));
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
    }

    @GetMapping("/get-training-results/{projectName}")
    public DetectionModelTrainingResults getTrainingResults(
           @RequestHeader("Authorization") String authorizationHeader,
           @PathVariable("projectName") String projectName) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try {
            return this.projectService.getDetectionModelTrainingResults(userName, projectName);
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        } catch (ModelHasntBeenTrainedException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Model has not been trained in provided project."
            );
        }
    }

    @GetMapping("/get-training-results-zip/{projectName}")
    public void downloadTrainingResultsZip(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("projectName") String projectName,
        HttpServletResponse response) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try (ZipOutputStream zipOut = new ZipOutputStream(response.getOutputStream())) {
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + projectName + ".zip\"");
            this.projectService.streamTrainingResultsDirectoryZip(userName, projectName, zipOut);
            zipOut.finish();
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        } catch (ModelHasntBeenTrainedException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Model has not been trained in provided project."
            );
        }
        catch (IOException e) {
            throw new RuntimeException("Error when streaming zip file." + e.getMessage());
        }
    }

    @GetMapping("/get-annotations-zip/{projectName}")
    public void downloadAnnotationsZip(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable("projectName") String projectName,
            HttpServletResponse response) {
        String userName = this.jwtUtil.getUserNameFromAuthorizationHeader(authorizationHeader);
        try (ZipOutputStream zipOut = new ZipOutputStream(response.getOutputStream())) {
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + projectName + ".zip\"");
            this.projectService.streamAnnotationsDirectoryZip(userName, projectName, zipOut);
            zipOut.finish();
            response.flushBuffer();
        }
        catch (ProjectDoesntExistException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project doesn't exist."
            );
        }
        catch (IOException e) {
            throw new RuntimeException("Error when streaming zip file." + e.getMessage());
        }
    }
}
