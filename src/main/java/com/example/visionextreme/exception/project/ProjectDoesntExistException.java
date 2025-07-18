package com.example.visionextreme.exception.project;

public class ProjectDoesntExistException extends Exception {
    public ProjectDoesntExistException(String userName, String projectName) {
        super("Project '" + projectName + "' does not exists for user '" + userName + "'.");
    }
}