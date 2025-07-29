package com.example.visionextreme.exception.project;

public class InvalidProjectNameException extends Exception {
    public InvalidProjectNameException(String projectName) {
        super(String.format("'%s' is not a valid project name.", projectName));
    }
}
