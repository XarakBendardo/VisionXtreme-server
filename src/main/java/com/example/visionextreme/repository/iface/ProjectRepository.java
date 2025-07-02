package com.example.visionextreme.repository.iface;

public interface ProjectRepository {
    boolean projectExists(String projectName);
    void createProject(String projectName);
    void createUserProjectsDir(String username);
}
