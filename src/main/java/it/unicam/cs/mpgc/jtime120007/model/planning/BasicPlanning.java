package it.unicam.cs.mpgc.jtime120007.model.planning;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class BasicPlanning implements Planning, Serializable {

    private static final long serialVersionUID = 1L;

    private static final class DateRange implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LocalDate start;
        private final LocalDate end;

        DateRange(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        boolean includes(LocalDate day) {
            return (day.isAfter(start) || day.isEqual(start))
                    && (day.isBefore(end) || day.isEqual(end));
        }
    }

    private final Map<Task, DateRange> schedule = new HashMap<>();

    @Override
    public void schedule(Task task, LocalDate start, LocalDate end) {
        Objects.requireNonNull(task, "task must not be null");
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");

        if (task.isCompleted()) {
            throw new IllegalArgumentException("Cannot schedule a completed task");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("start date must be on or before end date");
        }
        if (task.getEstimatedTime() == null) {
            throw new IllegalArgumentException("task must provide an estimated duration");
        }

        schedule.put(task, new DateRange(start, end));
    }

    @Override
    public Optional<LocalDate> getStartDate(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return Optional.ofNullable(schedule.get(task)).map(dr -> dr.start);
    }

    @Override
    public Optional<LocalDate> getEndDate(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return Optional.ofNullable(schedule.get(task)).map(dr -> dr.end);
    }

    public Duration getTotalPlannedDuration(LocalDate day) {
        Objects.requireNonNull(day, "day must not be null");
        Duration total = Duration.ZERO;
        for (Map.Entry<Task, DateRange> entry : schedule.entrySet()) {
            Task task = entry.getKey();
            DateRange range = entry.getValue();
            if (range.includes(day)) {
                Duration estimated = task.getEstimatedTime();
                if (estimated == null) {
                    throw new IllegalStateException("Scheduled task lacks estimated duration");
                }
                total = total.plus(estimated);
            }
        }
        return total;
    }
}

