package com.example.visionextreme.integration.project;

import com.example.visionextreme.FileSystemTestingUtil;
import com.example.visionextreme.controller.ProjectController;
import com.example.visionextreme.repository.iface.*;
import com.example.visionextreme.repository.impl.*;
import com.example.visionextreme.runner.iface.ModelRunner;
import com.example.visionextreme.runner.impl.CmdModelRunner;
import com.example.visionextreme.security.jwt.JwtUtil;
import com.example.visionextreme.service.ProjectService;
import com.example.visionextreme.util.FileSystemUtil;
import com.example.visionextreme.validator.iface.UploadImageValidator;
import com.example.visionextreme.validator.impl.FileSystemUploadImageValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.file.Path;
import java.util.Map;

import static org.mockito.Mockito.when;

@SpringBootTest(classes = {
        FileSystemUtil.class,
        FileSystemProjectRepository.class,
        FileSystemAnnotationRepository.class,
        FileSystemImageRepository.class,
        FileSystemUserRepository.class,
        FileSystemDetectionModelRepository.class,
        CmdModelRunner.class,
        ProjectService.class,
        FileSystemUploadImageValidator.class,
        ProjectController.class
})
public abstract class ProjectActionsIntegrationTestBase {
    @MockitoBean
    protected JwtUtil jwtUtil;

    @Autowired
    protected FileSystemUtil fileSystemUtil;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected AnnotationRepository annotationRepository;

    @Autowired
    protected ImageRepository imageRepository;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected DetectionModelRepository detectionModelRepository;

    @Autowired
    protected ModelRunner modelRunner;

    @Autowired
    protected ProjectService projectService;

    @Autowired
    protected UploadImageValidator uploadImageValidator;

    @Autowired
    protected ProjectController projectController;

    @TempDir
    protected Path tmpDir;

    protected final String authHeader = "TEST_AUTH_HEADER";

    protected final String userName = "TEST_USER";

    @BeforeEach
    public void baseSetup() {
        // configure file system util with temp directory
        new FileSystemTestingUtil()
                .configureFileSystemUtilWithTempDir(fileSystemUtil, tmpDir);

        // mock up jwt validation
        when(jwtUtil.getUserNameFromAuthorizationHeader(authHeader))
                .thenReturn(userName);

        // create test user
        userRepository.createUser(userName);
    }

    public void createProject(String projectName) {
        projectController.createProject(authHeader, Map.of("name", projectName));
    }
}
