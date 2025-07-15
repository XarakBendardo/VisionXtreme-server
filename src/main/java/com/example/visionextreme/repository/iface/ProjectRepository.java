package com.example.visionextreme.repository.iface;

import com.example.visionextreme.dto.Label;
import com.example.visionextreme.dto.Project;

import java.util.List;
import java.util.Map;

public interface ProjectRepository {
    boolean projectExists(String userName, String projectName);
    Project createProject(String userName, String projectName);
    // @TODO delete that from interface, this should be internal for file system implementation
    void createUserProjectsDir(String userName);
    List<String> getUserProjectList(String userName);
    void updateLabels(String userName, String projectName, Map<String, List<Label>> labels);
}
