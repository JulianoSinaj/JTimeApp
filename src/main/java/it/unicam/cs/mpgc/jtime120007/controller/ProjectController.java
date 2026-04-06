package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.util.List;
import java.util.Optional;

public interface ProjectController {

    Project createProject(String name);

    void registerProject(Project project);

    List<Project> listProjects();

    void setCurrentProject(Project project);

    Optional<Project> getCurrentProject();

    void addTaskToProject(Project project, Task task);

    void closeProject(Project project);

    /**
     * A project can be closed only if it is ACTIVE and all its tasks are completed.
     *
     * @param project project to check
     * @return true if the project can be closed, false otherwise
     */
    boolean canCloseProject(Project project);
}

