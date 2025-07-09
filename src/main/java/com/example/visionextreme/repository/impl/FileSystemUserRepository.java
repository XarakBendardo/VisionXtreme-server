package com.example.visionextreme.repository.impl;

import com.example.visionextreme.repository.iface.UserRepository;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class FileSystemUserRepository implements UserRepository {
    private final FileSystemUtil fileSystemUtil;

    public FileSystemUserRepository(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public final void createUser(String username) {
        try {
            Files.createFile(this.fileSystemUtil.getUserPath(username));
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public final boolean userExists(String username) {
        return Files.exists(this.fileSystemUtil.getUserPath(username));
    }
}
