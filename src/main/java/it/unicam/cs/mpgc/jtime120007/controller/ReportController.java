package it.unicam.cs.mpgc.jtime120007.controller;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.service.dto.ProjectReportDTO;
import java.time.LocalDate;

public interface ReportController {

    ProjectReportDTO generateProjectReport(Project project);

    ProjectReportDTO generateDateRangeReport(Project project, LocalDate startDate, LocalDate endDate);
}

