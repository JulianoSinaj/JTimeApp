package it.unicam.cs.mpgc.jtime120007.service.dto;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ProjectReportDTO {

    private final String projectName;
    private final Project.Status projectStatus;
    private final LocalDate creationDate;
    private final LocalDate completionDate;
    private final List<TaskReportDTO> tasks;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public ProjectReportDTO(String projectName,
                            Project.Status projectStatus,
                            LocalDate creationDate,
                            LocalDate completionDate,
                            List<TaskReportDTO> tasks) {
        this(projectName, projectStatus, creationDate, completionDate, tasks, null, null);
    }

    public ProjectReportDTO(String projectName,
                            Project.Status projectStatus,
                            LocalDate creationDate,
                            LocalDate completionDate,
                            List<TaskReportDTO> tasks,
                            LocalDate startDate,
                            LocalDate endDate) {
        this.projectName = Objects.requireNonNull(projectName, "projectName must not be null");
        this.projectStatus = Objects.requireNonNull(projectStatus, "projectStatus must not be null");
        this.creationDate = Objects.requireNonNull(creationDate, "creationDate must not be null");
        this.completionDate = completionDate;
        this.tasks = Collections.unmodifiableList(
            Objects.requireNonNull(tasks, "tasks must not be null")
        );
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static ProjectReportDTO fromProject(Project project, List<TaskReportDTO> tasks) {
        Objects.requireNonNull(project, "project must not be null");
        return new ProjectReportDTO(
            project.getName(),
            project.getStatus(),
            project.getCreationDate(),
            project.getCompletionDate().orElse(null),
            tasks
        );
    }

    public String getProjectName() {
        return projectName;
    }

    public Project.Status getProjectStatus() {
        return projectStatus;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public List<TaskReportDTO> getTasks() {
        return tasks;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isDateRangeReport() {
        return startDate != null && endDate != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjectReportDTO)) {
            return false;
        }
        ProjectReportDTO that = (ProjectReportDTO) o;
        return projectName.equals(that.projectName) &&
               projectStatus == that.projectStatus &&
               creationDate.equals(that.creationDate) &&
               Objects.equals(completionDate, that.completionDate) &&
               tasks.equals(that.tasks) &&
               Objects.equals(startDate, that.startDate) &&
               Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectName, projectStatus, creationDate, completionDate, tasks, startDate, endDate);
    }

    @Override
    public String toString() {
        return "ProjectReportDTO{" +
               "projectName='" + projectName + '\'' +
               ", projectStatus=" + projectStatus +
               ", creationDate=" + creationDate +
               ", completionDate=" + completionDate +
               ", tasks=" + tasks +
               ", startDate=" + startDate +
               ", endDate=" + endDate +
               '}';
    }
}
