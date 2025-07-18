package com.example.visionextreme.exception.user;

public class UserDoesntExistException extends Exception {
    public UserDoesntExistException(String userName) {
        super(String.format("User '%s' does not exist.", userName));
    }
}
