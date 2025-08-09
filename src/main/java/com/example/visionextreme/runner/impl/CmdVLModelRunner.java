package com.example.visionextreme.runner.impl;

import com.example.visionextreme.runner.iface.VLModelRunner;
import com.example.visionextreme.util.FileSystemUtil;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CmdVLModelRunner implements VLModelRunner {
    private final FileSystemUtil fileSystemUtil;

    public CmdVLModelRunner(FileSystemUtil fileSystemUtil) {
        this.fileSystemUtil = fileSystemUtil;
    }

    @Override
    public void runModel(String userName, String projectName) {
        if (this.fileSystemUtil.lockProjectDirectory(userName, projectName)) {
            new Thread(() -> {
                ProcessBuilder processBuilder = new ProcessBuilder();
                String scriptName = this.fileSystemUtil.getScriptsDir().resolve("run_model.py").toString();
                String modelName = this.fileSystemUtil.getDefaultModelPath().toString();
                String projectDir = this.fileSystemUtil.getProjectDir(userName, projectName).toString();
                String classes = String.join(
                        ",",
                        this.fileSystemUtil.readProjectConfig(userName, projectName).getClasses()
                );
                System.out.println(scriptName + ' ' + modelName + ' ' + projectDir + ' ' + classes);
                processBuilder.command("python3", scriptName, modelName, projectDir, classes);
                try {
                    Process process = processBuilder.start();
                    int exitCode = process.waitFor();
                    System.out.println(exitCode);
                } catch (IOException e) {
                    throw new RuntimeException("Error occurred when running model: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Error occurred when running model: " + e.getMessage());
                }
                finally {
                    this.fileSystemUtil.unlockProjectDirectory(userName, projectName);
                }
            }).start();
        }
    }
}
