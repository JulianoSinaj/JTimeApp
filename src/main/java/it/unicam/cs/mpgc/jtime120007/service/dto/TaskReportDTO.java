package it.unicam.cs.mpgc.jtime120007.service.dto;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.time.Duration;
import java.util.Objects;

public final class TaskReportDTO {

    private final String taskName;
    private final Task.Status status;
    private final Duration estimatedTime;
    private final Duration actualTime;

    public TaskReportDTO(String taskName, Task.Status status, Duration estimatedTime, Duration actualTime) {
        this.taskName = Objects.requireNonNull(taskName, "taskName must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.estimatedTime = estimatedTime;
        this.actualTime = actualTime;
    }

    public static TaskReportDTO fromTask(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        return new TaskReportDTO(
            task.getName(),
            task.getStatus(),
            task.getEstimatedTime(),
            task.getActualTime()
        );
    }

    public String getTaskName() {
        return taskName;
    }

    public Task.Status getStatus() {
        return status;
    }

    public Duration getEstimatedTime() {
        return estimatedTime;
    }

    public Duration getActualTime() {
        return actualTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaskReportDTO)) {
            return false;
        }
        TaskReportDTO that = (TaskReportDTO) o;
        return taskName.equals(that.taskName) &&
               status == that.status &&
               Objects.equals(estimatedTime, that.estimatedTime) &&
               Objects.equals(actualTime, that.actualTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskName, status, estimatedTime, actualTime);
    }

    @Override
    public String toString() {
        return "TaskReportDTO{" +
               "taskName='" + taskName + '\'' +
               ", status=" + status +
               ", estimatedTime=" + estimatedTime +
               ", actualTime=" + actualTime +
               '}';
    }
}
