package com.example.visionextreme.integration.project;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectDeletionTest extends ProjectActionsIntegrationTestBase {

    private final String projectName1 = "TEST_PROJECT_1";
    private final String projectName2 = "TEST_PROJECT_2";

    private void createProjects() {
        createProject(projectName1);
        createProject(projectName2);
    }

    @Test
    public void deleteProject_WithExistingProject_ShouldDeleteCorrectProject() {
        createProjects();
        projectController.deleteProject(authHeader, projectName1);

        List<String> projects = projectController.getUserProjectList(authHeader).getBody();
        assertEquals(1, projects.size());
        assertFalse(projects.contains(projectName1));
        assertTrue(projects.contains(projectName2));
    }

    @Test
    public void deleteProject_WithNonExistingProject_ShouldNotDeleteAnyProject() {
        createProjects();
        var expectedProjects = List.of(projectName1, projectName2);

        assertThrows(
                ResponseStatusException.class,
                () -> projectController.deleteProject(authHeader, "NON_EXISTING_PROJECT")
        );

        List<String> projects = projectController.getUserProjectList(authHeader).getBody();

        assertEquals(2, projects.size());
        assertTrue(projects.containsAll(expectedProjects));
    }
}
