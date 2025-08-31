package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.domain.Project;

import java.util.List;

public interface ProjectRepository {
    boolean projectExists(String userName, String projectName);
    Project createProject(String userName, String projectName);
    List<String> getUserProjectList(String userName);
    void deleteProject(String userName, String projectName);
}
