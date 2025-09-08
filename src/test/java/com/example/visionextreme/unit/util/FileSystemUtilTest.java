package com.example.visionextreme.unit.util;

import com.example.visionextreme.unit.FileSystemUnitTestBase;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class FileSystemUtilTest extends FileSystemUnitTestBase {
    private final String userName = "test_user";
    private final String projectName = "test_project";

    @Test
    public void fileSystemUtil_shouldNotBeNull() {
        assertNotNull(fileSystemUtil);
    }

    @Test
    public void userProjectsDir_shouldBeInsideProjectsStorageDir() {
        assertEquals(
                fileSystemUtil.getProjectsStorageDir().resolve(userName),
                fileSystemUtil.getUserProjectsDir(userName)
        );
    }

    @Test
    public void userProjectDir_shouldBeInsideUserProjectsDir() {
        assertEquals(
                fileSystemUtil.getUserProjectsDir(userName).resolve(projectName),
                fileSystemUtil.getProjectDir(userName, projectName)
        );
    }
}

