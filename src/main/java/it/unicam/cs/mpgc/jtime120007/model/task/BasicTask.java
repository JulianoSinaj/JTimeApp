package it.unicam.cs.mpgc.jtime120007.model.task;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class BasicTask implements Task, Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final Duration estimatedDuration;
    private Duration actualDuration;
    private Status status;
    private LocalDate plannedDate;

    public BasicTask(String title, Duration estimatedDuration) {
        this(UUID.randomUUID().toString(), title, estimatedDuration);
    }

    public BasicTask(String id, String title, Duration estimatedDuration) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        this.estimatedDuration = requirePositiveDuration(estimatedDuration, "estimatedDuration");
        this.status = Status.PLANNED;
        this.plannedDate = null;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return title;
    }

    @Override
    public Duration getEstimatedTime() {
        return estimatedDuration;
    }

    @Override
    public Duration getActualTime() {
        return actualDuration;
    }

    @Override
    public void setActualTime(Duration actualTime) {
        Objects.requireNonNull(actualTime, "actualTime must not be null");
        if (actualTime.isNegative()) {
            throw new IllegalArgumentException("actualTime cannot be negative");
        }
        this.actualDuration = actualTime;
        this.status = Status.COMPLETED;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public Optional<LocalDate> getPlannedDate() {
        return Optional.ofNullable(plannedDate);
    }

    @Override
    public void setPlannedDate(LocalDate plannedDate) {
        this.plannedDate = plannedDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BasicTask)) {
            return false;
        }
        BasicTask basicTask = (BasicTask) o;
        return id.equals(basicTask.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value;
    }

    private static Duration requirePositiveDuration(Duration duration, String field) {
        Objects.requireNonNull(duration, field + " must not be null");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return duration;
    }
}

