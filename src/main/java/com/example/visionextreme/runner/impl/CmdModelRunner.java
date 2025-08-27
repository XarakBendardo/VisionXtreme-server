package com.example.visionextreme.runner.impl;

import com.example.visionextreme.runner.iface.ModelRunner;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CmdModelRunner implements ModelRunner {
    private final FileSystemUtil fileSystemUtil;

    public CmdModelRunner(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void runVisionLanguageModel(String userName, String projectName) {
        String scriptName = this.fileSystemUtil.getScriptsDir().resolve("run_vl_model.py").toString();
        String modelName = this.fileSystemUtil.getDefaultVlModelPath().toString();
        String projectDir = this.fileSystemUtil.getProjectDir(userName, projectName).toString();
        String classes = String.join(
                ",",
                this.fileSystemUtil.readProjectConfig(userName, projectName).getClasses()
        );
        this.tryRunCommandInNewThreadWithLock(
                userName,
                projectName,
                "python3", scriptName, modelName, projectDir, classes
        );
    }

    @Override
    public boolean isVisionLanguageModelRunning(String userName, String projectName) {
        return this.fileSystemUtil.isProjectDirectoryLocked(userName, projectName);
    }

    @Override
    public void trainDetectionModel(String userName, String projectName) {
        String scriptName = this.fileSystemUtil.getScriptsDir().resolve("run_detection_model.py").toString();
        String modelName = this.fileSystemUtil.getDefaultDetectionModelPath().toString();
        String projectConfigPath = this.fileSystemUtil.getProjectConfigFilePath(userName, projectName).toString();
        String numEpochs = "1";
        this.tryRunCommandInNewThreadWithLock(
                userName,
                projectName,
                "python3", scriptName, modelName, projectConfigPath, numEpochs
        );
    }

    @Override
    public boolean isDetectionModelRunning(String userName, String projectName) {
        return this.fileSystemUtil.isProjectDirectoryLocked(userName, projectName);
    }

    private void tryRunCommandInNewThreadWithLock(String userName, String projectName, String... command) {
        if (this.fileSystemUtil.lockProjectDirectory(userName, projectName)) {
            new Thread(() -> {
                ProcessBuilder processBuilder = new ProcessBuilder();
                processBuilder.command(command);
                try {
                    Process process = processBuilder.start();
                    process.waitFor();
                } catch (IOException | InterruptedException e) {
                    throw new RuntimeException("Error occurred when running command: " + e.getMessage());
                }
                finally {
                    this.fileSystemUtil.unlockProjectDirectory(userName, projectName);
                }
            }).start();
        }
    }
}
