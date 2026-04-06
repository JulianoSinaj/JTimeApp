package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.ProjectRepository;
import it.unicam.cs.mpgc.jtime120007.service.ProjectClosure;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class ProjectOperations implements ProjectController {

    private final ProjectRepository projectRepository;
    private final Function<String, Project> projectFactory;
    private final BiConsumer<Project, Task> taskAdder;
    private final ProjectClosure projectClosure;
    private Optional<Project> currentProject = Optional.empty();

    public ProjectOperations(ProjectRepository projectRepository,
                                 Function<String, Project> projectFactory,
                                 BiConsumer<Project, Task> taskAdder,
                                 ProjectClosure projectClosure) {
        this.projectRepository = Objects.requireNonNull(projectRepository, "projectRepository must not be null");
        this.projectFactory = Objects.requireNonNull(projectFactory, "projectFactory must not be null");
        this.taskAdder = Objects.requireNonNull(taskAdder, "taskAdder must not be null");
        this.projectClosure = Objects.requireNonNull(projectClosure, "projectClosure must not be null");
    }

    @Override
    public Project createProject(String name) {
        Project project = projectFactory.apply(name);
        projectRepository.create(project);
        return project;
    }

    @Override
    public void registerProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        projectRepository.create(project);
    }

    @Override
    public List<Project> listProjects() {
        return projectRepository.findAll();
    }

    @Override
    public void setCurrentProject(Project project) {
        this.currentProject = Optional.ofNullable(project);
    }

    @Override
    public Optional<Project> getCurrentProject() {
        return currentProject;
    }

    @Override
    public void addTaskToProject(Project project, Task task) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(task, "task must not be null");
        taskAdder.accept(project, task);
    }

    @Override
    public void closeProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        projectClosure.closeProject(project);
        projectRepository.update(project);
    }

    @Override
    public boolean canCloseProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        return projectClosure.canCloseProject(project);
    }
}
