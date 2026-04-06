package it.unicam.cs.mpgc.jtime120007.model.project;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface Project {

    String getId();

    String getName();

    Status getStatus();

    LocalDate getCreationDate();

    Optional<LocalDate> getCompletionDate();

    List<Task> getTasks();

    List<Task> getActiveTasks();

    List<Task> getCompletedTasks();

    boolean isCompleted();

    /**
     * @param task task to add
     * @throws IllegalStateException    if the project is closed
     * @throws IllegalArgumentException if the task is already owned elsewhere or already present
     */
    void addTask(Task task);

    /**
     * @param task task to remove
     * @throws IllegalStateException if the project is closed
     */
    void removeTask(Task task);

    void closeProject();

    enum Status {
        ACTIVE,
        COMPLETED
    }
}

