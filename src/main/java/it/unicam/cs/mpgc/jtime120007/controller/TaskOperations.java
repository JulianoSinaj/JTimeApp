package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.TaskRepository;
import it.unicam.cs.mpgc.jtime120007.service.TaskCompletion;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class TaskOperations implements TaskController {

    private final TaskRepository taskRepository;
    private final BiFunction<String, Duration, Task> taskFactory;
    private final BiConsumer<Project, Task> projectTaskLinker;
    private final TaskCompletion taskCompletion;

    public TaskOperations(TaskRepository taskRepository,
                              BiFunction<String, Duration, Task> taskFactory,
                              BiConsumer<Project, Task> projectTaskLinker,
                              TaskCompletion taskCompletion) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.taskFactory = Objects.requireNonNull(taskFactory, "taskFactory must not be null");
        this.projectTaskLinker = Objects.requireNonNull(projectTaskLinker, "projectTaskLinker must not be null");
        this.taskCompletion = Objects.requireNonNull(taskCompletion, "taskCompletion must not be null");
    }

    @Override
    public Task createTask(String name, Duration estimatedTime) {
        Task task = taskFactory.apply(name, estimatedTime);
        taskRepository.create(task);
        return task;
    }

    @Override
    public void registerTask(Project project, Task task) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(task, "task must not be null");
        projectTaskLinker.accept(project, task);
        taskRepository.update(task);
    }

    @Override
    public List<Task> listTasks(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        return project.getTasks();
    }

    @Override
    public void completeTask(Task task, Duration actualTime) {
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(actualTime, "actualTime must not be null");
        taskCompletion.completeTask(task, actualTime);
        taskRepository.update(task);
    }

    @Override
    public void deleteTask(Project project, Task task) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(task, "task must not be null");
        taskCompletion.deleteTask(project, task);
        taskRepository.deleteById(task.getId());
    }

    @Override
    public boolean canCompleteTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return taskCompletion.canCompleteTask(task);
    }

    @Override
    public boolean canDeleteTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return taskCompletion.canDeleteTask(task);
    }
}
