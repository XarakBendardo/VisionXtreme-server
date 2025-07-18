package com.example.visionextreme.exception.project;

public class ProjectAlreadyExistsException extends Exception {
    public ProjectAlreadyExistsException(String userName, String projectName) {
        super("Project '" + projectName + "' already exists for user '" + userName + "'.");
    }
}
