package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.service.ReportBuilder;
import it.unicam.cs.mpgc.jtime120007.service.dto.ProjectReportDTO;
import java.time.LocalDate;
import java.util.Objects;

public class ReportOperations implements ReportController {

    private final ReportBuilder reportBuilder;

    public ReportOperations(ReportBuilder reportBuilder) {
        this.reportBuilder = Objects.requireNonNull(reportBuilder, "reportBuilder must not be null");
    }

    @Override
    public ProjectReportDTO generateProjectReport(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        return reportBuilder.reportByProject(project);
    }

    @Override
    public ProjectReportDTO generateDateRangeReport(Project project, LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(project, "project must not be null");
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        return reportBuilder.reportByDateRange(project, startDate, endDate);
    }
}
