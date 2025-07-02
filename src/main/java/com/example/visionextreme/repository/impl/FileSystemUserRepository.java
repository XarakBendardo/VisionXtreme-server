package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class FileSystemUserRepository implements UserRepository {
    @Value("${storage.directory.users}")
    private String usersStorageDir;

    @Override
    public final void createUser(String username) {
        try {
            Files.createFile(this.getUserPath(username));
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public final boolean userExists(String username) {
        return Files.exists(this.getUserPath(username));
    }

    private Path getUserPath(String username) {
        return Paths.get(this.usersStorageDir + "/" + username);
    }
}
