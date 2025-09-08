package com.example.visionextreme.unit.controller;

import com.example.visionextreme.controller.ProjectController;
import com.example.visionextreme.exception.user.UserDoesntExistException;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private ProjectController projectController;

    @Test
    void getUserProjectList_OnExistingUser_ShouldReturnListOfProjects() throws Exception {
        String token = "Bearer some.jwt.token";
        String username = "john.doe";
        List<String> projects = Arrays.asList("Project A", "Project B");

        when(jwtUtil.getUserNameFromAuthorizationHeader(token))
                .thenReturn(username);
        when(projectService.getUserProjectList(username))
                .thenReturn(projects);

        ResponseEntity<List<String>> response = projectController.getUserProjectList(token);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(projects, response.getBody());
    }

    @Test
    void getUserProjectList_OnNonExistingUser_ShouldThrowNotFoundException() throws Exception {
        String token = "Bearer some.jwt.token";
        String username = "nonexistent.user";

        when(jwtUtil.getUserNameFromAuthorizationHeader(token))
                .thenReturn(username);
        when(projectService.getUserProjectList(username))
                .thenThrow(new UserDoesntExistException(username));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectController.getUserProjectList(token)
        );
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}