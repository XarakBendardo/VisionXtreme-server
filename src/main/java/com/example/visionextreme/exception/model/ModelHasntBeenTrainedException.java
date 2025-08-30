package com.example.visionextreme.exception.model;

public class ModelHasntBeenTrainedException extends Exception {
    public ModelHasntBeenTrainedException(String userName, String projectName) {
        super(
                String.format("Detection model has not been trained in project %s of user %s", projectName, userName)
        );
    }
}
