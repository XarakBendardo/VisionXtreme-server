package com.example.visionextreme.unit;

import com.example.visionextreme.FileSystemTestingUtil;
import com.example.visionextreme.util.FileSystemUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

public abstract class FileSystemUnitTestBase {
    @TempDir
    Path tmpDir;

    protected FileSystemUtil fileSystemUtil;

    @BeforeEach
    void setUp() {
        fileSystemUtil = new FileSystemUtil();
        FileSystemTestingUtil fileSystemTestingUtil = new FileSystemTestingUtil();
        fileSystemTestingUtil.configureFileSystemUtilWithTempDir(fileSystemUtil, tmpDir);
    }
}
