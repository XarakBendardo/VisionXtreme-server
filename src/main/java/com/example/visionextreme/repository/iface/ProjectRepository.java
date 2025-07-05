package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.Project;

import java.util.List;

public interface ProjectRepository {
    boolean projectExists(String userName, String projectName);
    Project createProject(String userName, String projectName);
    void createUserProjectsDir(String userName);
    List<String> getUserProjectList(String userName);
}
