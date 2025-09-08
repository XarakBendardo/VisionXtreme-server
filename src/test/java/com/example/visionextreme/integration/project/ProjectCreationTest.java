package com.example.visionextreme.integration.project;

import com.example.visionextreme.dto.domain.Project;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectCreationTest extends ProjectActionsIntegrationTestBase {
    @Test
    public void createProject_WithValidUserAndNewProjectName_ShouldReturnTheProject() {
        String projectName = "TEST_PROJECT";
        Map<String, String> requestBody = Map.of("name", projectName);

        ResponseEntity<Project> response = projectController.createProject(authHeader, requestBody);
        Project project = response.getBody();

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(userName, project.owner());
        assertEquals(projectName, project.name());
    }

    @Test
    public void createProject_WithValidUserAndNewProjectName_ShouldCreateTheProject() {
        String projectName = "TEST_PROJECT";
        Map<String, String> requestBody = Map.of("name", projectName);

        projectController.createProject(authHeader, requestBody);
        assertTrue(projectRepository.projectExists(userName, projectName));
    }

    @Test
    public void createProject_WithValidUserAndExistingProjectName_ShouldReturnConflict() {
        String projectName = "TEST_PROJECT";
        Map<String, String> requestBody = Map.of("name", projectName);
        projectController.createProject(authHeader, requestBody);

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> projectController.createProject(authHeader, requestBody)
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
