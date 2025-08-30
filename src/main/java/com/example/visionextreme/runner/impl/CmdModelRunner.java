package com.example.visionextreme.runner.impl;

import com.example.visionextreme.dto.domain.TrainingInfo;
import com.example.visionextreme.runner.iface.ModelRunner;
import com.example.visionextreme.util.FileSystemUtil;
import static com.example.visionextreme.util.FileSystemUtil.LockReason;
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
                LockReason.VL_MODEL_RUNNING,
                "python3", scriptName, modelName, projectDir, classes
        );
    }

    @Override
    public boolean isVisionLanguageModelRunning(String userName, String projectName) {
        return this.fileSystemUtil.getDirectoryLockReason(userName, projectName) == LockReason.VL_MODEL_RUNNING;
    }

    @Override
    public void trainDetectionModel(String userName, String projectName, TrainingInfo trainingInfo) {
        String scriptName = this.fileSystemUtil.getScriptsDir().resolve("run_detection_model.py").toString();
        String modelName = this.fileSystemUtil.getDefaultDetectionModelPath().toString();
        String projectConfigPath = this.fileSystemUtil.getProjectDir(userName, projectName).toString();
        String numEpochs = String.valueOf(trainingInfo.epochsCount());
        this.tryRunCommandInNewThreadWithLock(
                userName,
                projectName,
                LockReason.DETECTION_MODEL_TRAINING,
                "python3", scriptName, modelName, projectConfigPath, numEpochs
        );
    }

    @Override
    public boolean isDetectionModelTrainingRunning(String userName, String projectName) {
        return this.fileSystemUtil.getDirectoryLockReason(userName, projectName) == LockReason.DETECTION_MODEL_TRAINING;
    }

    private void tryRunCommandInNewThreadWithLock(
            String userName,
            String projectName,
            LockReason lockReason,
            String... command) {
        if (this.fileSystemUtil.lockProjectDirectory(userName, projectName, lockReason)) {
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
