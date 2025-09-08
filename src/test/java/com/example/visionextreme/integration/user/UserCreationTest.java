    package com.example.visionextreme.integration.user;

    import com.example.visionextreme.FileSystemTestingUtil;
    import com.example.visionextreme.repository.impl.FileSystemUserRepository;
    import com.example.visionextreme.service.UserService;
    import com.example.visionextreme.util.FileSystemUtil;
    import static org.junit.jupiter.api.Assertions.*;
    import org.junit.jupiter.api.BeforeEach;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.api.io.TempDir;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.boot.test.context.SpringBootTest;

    import java.nio.file.Files;
    import java.nio.file.Path;

    @SpringBootTest(classes = {
            FileSystemUtil.class,
            FileSystemUserRepository.class,
            UserService.class
    })
    public class UserCreationTest {

        @Autowired
        private FileSystemUtil fileSystemUtil;

        @Autowired
        private UserService userService;

        @TempDir
        private Path tmpDir;

        @BeforeEach
        public void configureFileSystemUtilWithTempDir() {
            new FileSystemTestingUtil()
                    .configureFileSystemUtilWithTempDir(fileSystemUtil, tmpDir);
        }

        @Test
        public void creatIfDoesntExist_WithNonExistingUser_ShouldCreateUsersDirectories() {
            String userName = "test_user";
            userService.createIfDoesntExist(userName);

            assertTrue(Files.exists(fileSystemUtil.getUserPath(userName)));
            assertTrue(Files.exists(fileSystemUtil.getUserProjectsDir(userName)));
        }
    }
