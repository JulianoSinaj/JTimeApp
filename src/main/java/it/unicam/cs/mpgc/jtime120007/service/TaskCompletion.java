package it.unicam.cs.mpgc.jtime120007.service;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.util.Objects;

public class TaskCompletion {

    /**
     * @param task task to complete
     * @param actualTime actual time spent (must be >= 0)
     * @throws TaskValidationException if actualTime is negative
     */
    public void completeTask(Task task, Duration actualTime) {
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(actualTime, "actualTime must not be null");

        if (actualTime.isNegative()) {
            throw new TaskValidationException(
                "Cannot complete task '" + task.getName() + 
                "': actualTime cannot be negative (provided: " + formatDuration(actualTime) + ")"
            );
        }

        task.setActualTime(actualTime);
    }

    /**
     * @param project project containing the task
     * @param task task to delete
     * @throws TaskValidationException if the task is completed
     */
    public void deleteTask(Project project, Task task) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(task, "task must not be null");

        if (task.isCompleted()) {
            throw new TaskValidationException(
                "Cannot delete task '" + task.getName() + 
                "': completed tasks cannot be deleted"
            );
        }

        if (!project.getTasks().contains(task)) {
            throw new TaskValidationException(
                "Cannot delete task '" + task.getName() + 
                "': task does not belong to project '" + project.getName() + "'"
            );
        }

        project.removeTask(task);
    }

    public boolean canDeleteTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return !task.isCompleted();
    }

    public boolean canCompleteTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return !task.isCompleted();
    }

    private static String formatDuration(Duration duration) {
        if (duration == null) {
            return "null";
        }
        long hours = duration.toHours();
        long minutes = duration.minusHours(hours).toMinutes();
        if (hours > 0 && minutes > 0) {
            return hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h";
        } else if (minutes > 0) {
            return minutes + "m";
        } else {
            return "0m";
        }
    }
}
