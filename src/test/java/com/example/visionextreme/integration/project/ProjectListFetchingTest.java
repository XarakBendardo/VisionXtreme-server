package com.example.visionextreme.integration.project;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectListFetchingTest extends ProjectActionsIntegrationTestBase {
    @Test
    public void getUserProjectList_WithUserHavingNoProjects_ShouldReturnEmptyList() {
        List<String> projects = projectController.getUserProjectList(authHeader).getBody();

        assertTrue(projects.isEmpty());
    }

    @Test
    public void getUserProjectList_AfterUserCreatedProjects_ShouldReturnListOfProjects() {
        String projectName1 = "TEST_PROJECT_1";
        String projectName2 = "TEST_PROJECT_2";
        var expectedProjects = List.of(projectName1, projectName2);
        createProject(projectName1);
        createProject(projectName2);

        List<String> projects = projectController.getUserProjectList(authHeader).getBody();

        assertEquals(expectedProjects.size(), projects.size());
        assertTrue(projects.containsAll(expectedProjects));
    }
}
