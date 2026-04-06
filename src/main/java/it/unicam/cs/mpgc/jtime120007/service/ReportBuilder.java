package it.unicam.cs.mpgc.jtime120007.service;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.service.dto.ProjectReportDTO;
import it.unicam.cs.mpgc.jtime120007.service.dto.TaskReportDTO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReportBuilder {

    public ProjectReportDTO reportByProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        List<TaskReportDTO> taskReports = new ArrayList<>();
        for (Task task : project.getTasks()) {
            taskReports.add(TaskReportDTO.fromTask(task));
        }

        return ProjectReportDTO.fromProject(project, taskReports);
    }

    /**
     * @param project project to generate report for
     * @param startDate start date (must not be null)
     * @param endDate end date (must not be null)
     * @return project report DTO
     * @throws IllegalArgumentException if startDate is after endDate
     */
    public ProjectReportDTO reportByDateRange(Project project, LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }

        List<TaskReportDTO> taskReports = new ArrayList<>();
        for (Task task : project.getTasks()) {
            if (isTaskInDateRange(task, startDate, endDate)) {
                taskReports.add(TaskReportDTO.fromTask(task));
            }
        }

        return new ProjectReportDTO(
            project.getName(),
            project.getStatus(),
            project.getCreationDate(),
            project.getCompletionDate().orElse(null),
            taskReports,
            startDate,
            endDate
        );
    }

    private boolean isTaskInDateRange(Task task, LocalDate startDate, LocalDate endDate) {
        return task.getPlannedDate()
            .map(plannedDate -> !plannedDate.isBefore(startDate) && !plannedDate.isAfter(endDate))
            .orElse(true);
    }
}
