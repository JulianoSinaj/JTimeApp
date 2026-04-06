package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.util.List;

public interface TaskController {

    Task createTask(String name, Duration estimatedTime);

    void registerTask(Project project, Task task);

    List<Task> listTasks(Project project);

    void completeTask(Task task, Duration actualTime);

    /**
     * The task can only be deleted if it is not completed.
     *
     * @param project project containing the task
     * @param task task to delete
     */
    void deleteTask(Project project, Task task);

    boolean canCompleteTask(Task task);

    boolean canDeleteTask(Task task);
}

