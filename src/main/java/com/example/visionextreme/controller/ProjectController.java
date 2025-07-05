package com.example.visionextreme.controller;

import com.example.visionextreme.dto.Project;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    private final JwtUtil jwtUtil;
    private final ProjectService projectService;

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
}
