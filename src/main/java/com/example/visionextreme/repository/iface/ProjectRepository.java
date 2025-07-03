package com.example.visionextreme.repository.iface;

import java.util.List;

public interface ProjectRepository {
    boolean projectExists(String projectName);
    void createProject(String projectName);
    void createUserProjectsDir(String userName);
    List<String> getUserProjectList(String userName);
}
