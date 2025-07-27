package com.example.visionextreme.exception.image;

public class ImageDoesntExistException extends Exception {
    public ImageDoesntExistException(String userName, String projectName, String imageName) {
        super(
            String.format("Image '%s' does not exist in project '%s' of user '%s'", imageName, projectName, userName)
        );
    }
}
