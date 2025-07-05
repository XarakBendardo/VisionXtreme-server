package com.example.visionextreme.controller;

import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import com.example.visionextreme.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final ProjectService projectService;

    private final JwtUtil jwtUtil;

    public UserController(UserService userService, ProjectService projectService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.projectService = projectService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public void createUser() {

    }

    @GetMapping("/projects")
    public ResponseEntity<List<String>> getUserProjectList(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        String userName = this.jwtUtil.getUserEmailFromJwtToken(token);
        return ResponseEntity.ok(this.projectService.getUserProjectList(userName));
    }
}
