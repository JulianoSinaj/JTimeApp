package it.unicam.cs.mpgc.jtime120007.model.task;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

public interface Task {

    String getId();

    String getName();

    Duration getEstimatedTime();

    Duration getActualTime();

    /**
     * @param actualTime new actual effort value
     */
    void setActualTime(Duration actualTime);

    Status getStatus();

    boolean isCompleted();

    Optional<LocalDate> getPlannedDate();

    /**
     * @param plannedDate date when the task is planned (nullable)
     */
    void setPlannedDate(LocalDate plannedDate);

    enum Status {
        PLANNED,
        COMPLETED
    }
}

