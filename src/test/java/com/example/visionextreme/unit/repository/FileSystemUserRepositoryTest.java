package com.example.visionextreme.unit.repository;


import com.example.visionextreme.repository.impl.FileSystemUserRepository;
import com.example.visionextreme.unit.FileSystemUnitTestBase;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;

public class FileSystemUserRepositoryTest  extends FileSystemUnitTestBase {
    private FileSystemUserRepository userRepository;
    private final String userName = "test_user";

    @BeforeEach
    public void setupRepository() {
        userRepository = new FileSystemUserRepository(fileSystemUtil);
    }

    @Test
    public void userExistsOnNonExistingUser_ShouldReturnFalse() {
        assertFalse(userRepository.userExists(userName));
    }

    @Test
    public void userExistsOnExistingUser_ShouldReturnTrue() {
        userRepository.createUser(userName);

        assertTrue(userRepository.userExists(userName));
    }

    @Test
    public void createUser_shouldCreteUserProjectsDir() {
        userRepository.createUser(userName);

        assertTrue(Files.exists(fileSystemUtil.getUserProjectsDir(userName)));
    }
}
