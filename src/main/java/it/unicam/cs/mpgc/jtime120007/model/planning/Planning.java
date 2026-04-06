package it.unicam.cs.mpgc.jtime120007.model.planning;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

public interface Planning {

    /**
     * @param task  task to schedule
     * @param start start date (inclusive)
     * @param end   end date (inclusive)
     */
    void schedule(Task task, LocalDate start, LocalDate end);

    Optional<LocalDate> getStartDate(Task task);

    Optional<LocalDate> getEndDate(Task task);

    /**
     * A task contributes to a day's workload if the day falls within the task's
     * scheduled date range.
     *
     * @param day date to compute workload for (must not be null)
     * @return total estimated duration for all tasks scheduled on the given date
     */
    Duration getTotalPlannedDuration(LocalDate day);
}
