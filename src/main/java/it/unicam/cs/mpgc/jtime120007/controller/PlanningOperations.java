package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.planning.Planning;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.service.TaskScheduling;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class PlanningOperations implements PlanningController {

    private final TaskScheduling taskScheduling;

    public PlanningOperations(TaskScheduling taskScheduling) {
        this.taskScheduling = Objects.requireNonNull(taskScheduling, "taskScheduling must not be null");
    }

    @Override
    public void scheduleTask(Planning planning, Task task, LocalDate start, LocalDate end) {
        Objects.requireNonNull(planning, "planning must not be null");
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        planning.schedule(task, start, end);
        task.setPlannedDate(start);
    }

    @Override
    public Optional<LocalDate> getStartDate(Planning planning, Task task) {
        Objects.requireNonNull(planning, "planning must not be null");
        Objects.requireNonNull(task, "task must not be null");
        return planning.getStartDate(task);
    }

    @Override
    public Optional<LocalDate> getEndDate(Planning planning, Task task) {
        Objects.requireNonNull(planning, "planning must not be null");
        Objects.requireNonNull(task, "task must not be null");
        return planning.getEndDate(task);
    }

    @Override
    public void planTaskOnDate(Planning planning, Task task, LocalDate day) {
        Objects.requireNonNull(planning, "planning must not be null");
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(day, "day must not be null");
        taskScheduling.planTaskOnDate(task, day);
    }

    @Override
    public Duration computeWorkloadForDate(Planning planning, LocalDate day) {
        Objects.requireNonNull(planning, "planning must not be null");
        Objects.requireNonNull(day, "day must not be null");
        return taskScheduling.computeWorkloadForDate(day);
    }

    @Override
    public boolean canPlanTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return taskScheduling.canPlanTask(task);
    }

    @Override
    public boolean exceedsWorkloadThreshold(Duration currentWorkload, Duration taskEstimated, Duration threshold) {
        Objects.requireNonNull(currentWorkload, "currentWorkload must not be null");
        Objects.requireNonNull(threshold, "threshold must not be null");
        return taskScheduling.exceedsWorkloadThreshold(currentWorkload, taskEstimated, threshold);
    }

    @Override
    public Duration calculateNewWorkload(Duration currentWorkload, Duration taskEstimated) {
        Objects.requireNonNull(currentWorkload, "currentWorkload must not be null");
        return taskScheduling.calculateNewWorkload(currentWorkload, taskEstimated);
    }

    @Override
    public Duration calculateExcess(Duration workload, Duration threshold) {
        Objects.requireNonNull(workload, "workload must not be null");
        Objects.requireNonNull(threshold, "threshold must not be null");
        return taskScheduling.calculateExcess(workload, threshold);
    }
}
