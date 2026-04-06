package it.unicam.cs.mpgc.jtime120007.view;

import it.unicam.cs.mpgc.jtime120007.controller.PlanningController;
import it.unicam.cs.mpgc.jtime120007.controller.ProjectController;
import it.unicam.cs.mpgc.jtime120007.controller.ReportController;
import it.unicam.cs.mpgc.jtime120007.controller.TaskController;
import it.unicam.cs.mpgc.jtime120007.model.planning.Planning;
import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.service.dto.ProjectReportDTO;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ViewControllerBinder {

    private final ProjectController projectController;
    private final TaskController taskController;
    private final PlanningController planningController;
    private final Planning planning;
    private final ReportController reportController;
    private final Consumer<String> messageSink;

    public ViewControllerBinder(ProjectController projectController,
                                TaskController taskController,
                                PlanningController planningController,
                                Planning planning,
                                ReportController reportController,
                                Consumer<String> messageSink) {
        this.projectController = Objects.requireNonNull(projectController);
        this.taskController = Objects.requireNonNull(taskController);
        this.planningController = Objects.requireNonNull(planningController);
        this.planning = Objects.requireNonNull(planning);
        this.reportController = Objects.requireNonNull(reportController);
        this.messageSink = Objects.requireNonNull(messageSink);
    }

    public List<Project> listProjects() {
        try {
            return projectController.listProjects();
        } catch (Exception ex) {
            notifyError(ex);
            return Collections.emptyList();
        }
    }

    public List<Task> listTasks(Project project) {
        try {
            return taskController.listTasks(project);
        } catch (Exception ex) {
            notifyError(ex);
            return Collections.emptyList();
        }
    }

    public Project createProject(String name) {
        try {
            return projectController.createProject(name);
        } catch (Exception ex) {
            notifyError(ex);
            return null;
        }
    }

    public Task createTask(Project project, String name, Duration estimated) {
        try {
            Task task = taskController.createTask(name, estimated);
            taskController.registerTask(project, task);
            return task;
        } catch (Exception ex) {
            notifyError(ex);
            return null;
        }
    }

    public void completeTask(Task task, Duration actual) {
        try {
            taskController.completeTask(task, actual);
        } catch (Exception ex) {
            notifyError(ex);
        }
    }

    public void planTask(Task task, LocalDate date) {
        try {
            planningController.planTaskOnDate(planning, task, date);
        } catch (Exception ex) {
            notifyError(ex);
        }
    }

    public Duration computeWorkloadForDate(LocalDate date) {
        try {
            return planningController.computeWorkloadForDate(planning, date);
        } catch (Exception ex) {
            notifyError(ex);
            return Duration.ZERO;
        }
    }

    public boolean canCloseProject(Project project) {
        try {
            return projectController.canCloseProject(project);
        } catch (Exception ex) {
            notifyError(ex);
            return false;
        }
    }

    public void closeProject(Project project) {
        try {
            projectController.closeProject(project);
        } catch (Exception ex) {
            notifyError(ex);
        }
    }

    public void deleteTask(Project project, Task task) {
        try {
            taskController.deleteTask(project, task);
        } catch (Exception ex) {
            notifyError(ex);
        }
    }

    public ProjectReportDTO generateProjectReport(Project project) {
        try {
            return reportController.generateProjectReport(project);
        } catch (Exception ex) {
            notifyError(ex);
            return null;
        }
    }

    public ProjectReportDTO generateDateRangeReport(Project project, LocalDate startDate, LocalDate endDate) {
        try {
            return reportController.generateDateRangeReport(project, startDate, endDate);
        } catch (Exception ex) {
            notifyError(ex);
            return null;
        }
    }

    public boolean canCompleteTask(Task task) {
        try {
            return taskController.canCompleteTask(task);
        } catch (Exception ex) {
            notifyError(ex);
            return false;
        }
    }

    public boolean canDeleteTask(Task task) {
        try {
            return taskController.canDeleteTask(task);
        } catch (Exception ex) {
            notifyError(ex);
            return false;
        }
    }

    public boolean canPlanTask(Task task) {
        try {
            return planningController.canPlanTask(task);
        } catch (Exception ex) {
            notifyError(ex);
            return false;
        }
    }

    public boolean exceedsWorkloadThreshold(Duration currentWorkload, Duration taskEstimated, Duration threshold) {
        try {
            return planningController.exceedsWorkloadThreshold(currentWorkload, taskEstimated, threshold);
        } catch (Exception ex) {
            notifyError(ex);
            return false;
        }
    }

    public Duration calculateNewWorkload(Duration currentWorkload, Duration taskEstimated) {
        try {
            return planningController.calculateNewWorkload(currentWorkload, taskEstimated);
        } catch (Exception ex) {
            notifyError(ex);
            return currentWorkload;
        }
    }

    public Duration calculateExcess(Duration workload, Duration threshold) {
        try {
            return planningController.calculateExcess(workload, threshold);
        } catch (Exception ex) {
            notifyError(ex);
            return Duration.ZERO;
        }
    }

    private void notifyError(Exception ex) {
        messageSink.accept("Operation failed: " + ex.getMessage());
    }
}

