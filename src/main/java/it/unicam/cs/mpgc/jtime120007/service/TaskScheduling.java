package it.unicam.cs.mpgc.jtime120007.service;

import it.unicam.cs.mpgc.jtime120007.model.planning.Planning;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;

public class TaskScheduling {

    private final Planning planning;

    public TaskScheduling(Planning planning) {
        this.planning = Objects.requireNonNull(planning, "planning must not be null");
    }

    /**
     * @param task task to plan
     * @param day date to assign the task to
     * @throws TaskValidationException if the task cannot be planned
     */
    public void planTaskOnDate(Task task, LocalDate day) {
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(day, "day must not be null");

        if (task.isCompleted()) {
            throw new TaskValidationException(
                "Cannot plan task '" + task.getName() + 
                "': completed tasks cannot be planned"
            );
        }

        if (task.getEstimatedTime() == null) {
            throw new TaskValidationException(
                "Cannot plan task '" + task.getName() + 
                "': task must have an estimated duration"
            );
        }

        planning.schedule(task, day, day);
        task.setPlannedDate(day);
    }

    public Duration computeWorkloadForDate(LocalDate day) {
        Objects.requireNonNull(day, "day must not be null");
        return planning.getTotalPlannedDuration(day);
    }

    public java.util.Optional<LocalDate> getPlannedDate(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return planning.getStartDate(task);
    }

    public boolean canPlanTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return !task.isCompleted();
    }

    public boolean exceedsWorkloadThreshold(Duration currentWorkload, Duration taskEstimated, Duration threshold) {
        Objects.requireNonNull(currentWorkload, "currentWorkload must not be null");
        Objects.requireNonNull(threshold, "threshold must not be null");
        if (taskEstimated == null) {
            return false;
        }
        Duration newWorkload = currentWorkload.plus(taskEstimated);
        return newWorkload.compareTo(threshold) > 0;
    }

    public Duration calculateNewWorkload(Duration currentWorkload, Duration taskEstimated) {
        Objects.requireNonNull(currentWorkload, "currentWorkload must not be null");
        if (taskEstimated == null) {
            return currentWorkload;
        }
        return currentWorkload.plus(taskEstimated);
    }

    public Duration calculateExcess(Duration workload, Duration threshold) {
        Objects.requireNonNull(workload, "workload must not be null");
        Objects.requireNonNull(threshold, "threshold must not be null");
        if (workload.compareTo(threshold) <= 0) {
            return Duration.ZERO;
        }
        return workload.minus(threshold);
    }
}
