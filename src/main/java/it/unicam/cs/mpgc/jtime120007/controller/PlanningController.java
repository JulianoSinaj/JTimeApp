package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.planning.Planning;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

public interface PlanningController {

    void scheduleTask(Planning planning, Task task, LocalDate start, LocalDate end);

    Optional<LocalDate> getStartDate(Planning planning, Task task);

    Optional<LocalDate> getEndDate(Planning planning, Task task);

    void planTaskOnDate(Planning planning, Task task, LocalDate day);

    java.time.Duration computeWorkloadForDate(Planning planning, LocalDate day);

    boolean canPlanTask(Task task);

    boolean exceedsWorkloadThreshold(Duration currentWorkload, Duration taskEstimated, Duration threshold);

    Duration calculateNewWorkload(Duration currentWorkload, Duration taskEstimated);

    Duration calculateExcess(Duration workload, Duration threshold);
}
