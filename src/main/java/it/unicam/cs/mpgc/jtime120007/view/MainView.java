package it.unicam.cs.mpgc.jtime120007.view;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainView extends BorderPane {

    private final ViewControllerBinder binder;

    private static final Duration WORKLOAD_THRESHOLD = Duration.ofHours(8);

    private final ObservableList<Project> projects = FXCollections.observableArrayList();
    private final ObservableList<Task> tasks = FXCollections.observableArrayList();

    private final ListView<Project> projectList = new ListView<>(projects);
    private final ListView<Task> taskList = new ListView<>(tasks);
    private final Button closeProjectButton = new Button("Close Project");
    private final Button deleteTaskButton = new Button("Delete Task");
    private final Button addTaskButton = new Button("Add Task");
    private final Button completeTaskButton = new Button("Complete Task");
    private final Button planTaskButton = new Button("Plan Task");
    private final Button reportButton = new Button("Report");
    
    private final TextField taskNameField = new TextField();
    private final TextField taskStatusField = new TextField();
    private final TextField estimatedTimeField = new TextField();
    private final TextField actualTimeField = new TextField();
    private final TextField plannedDateField = new TextField();
    
    private final DatePicker planningDatePicker = new DatePicker(LocalDate.now());
    private final Label workloadLabel = new Label("Workload: 0h 0m");
    private final Label workloadWarningLabel = new Label();
    private final Button assignTaskButton = new Button("Assign Task to Date");

    public MainView(ViewControllerBinder binder) {
        this.binder = binder;
        buildLayout();
        refreshProjects();
    }

    private void buildLayout() {
        setPadding(new Insets(10));

        projectList.setPlaceholder(new Label("No projects available.\nClick 'Add Project' to create one."));
        projectList.setCellFactory(param -> new ListCell<Project>() {
            @Override
            protected void updateItem(Project project, boolean empty) {
                super.updateItem(project, empty);
                if (empty || project == null) {
                    setText(null);
                    setTextFill(null);
                } else {
                    setText(project.getName());
                    if (project.getStatus() == Project.Status.COMPLETED) {
                        setTextFill(Color.GRAY);
                    } else {
                        setTextFill(Color.BLACK);
                    }
                }
            }
        });

        taskList.setPlaceholder(new Label("No tasks available.\nSelect a project and click 'Add Task' to create one."));
        taskList.setCellFactory(param -> new ListCell<Task>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setText(null);
                    setTextFill(null);
                } else {
                    setText(task.getName());
                    if (task.getStatus() == Task.Status.COMPLETED) {
                        setTextFill(Color.GRAY);
                    } else {
                        setTextFill(Color.BLACK);
                    }
                }
            }
        });

        VBox leftPane = new VBox(8, new Label("Projects"), projectList, buildProjectButtons());
        VBox centerPane = new VBox(8, new Label("Tasks"), taskList, buildTaskButtons());
        VBox rightPane = new VBox(8, new Label("Task Details"), buildTaskDetailsPanel());
        VBox bottomPane = buildPlanningPanel();

        leftPane.setPadding(new Insets(0, 10, 0, 0));
        centerPane.setPadding(new Insets(0, 10, 0, 10));
        rightPane.setPadding(new Insets(0, 0, 0, 10));
        bottomPane.setPadding(new Insets(10));

        setLeft(leftPane);
        setCenter(centerPane);
        setRight(rightPane);
        setBottom(bottomPane);

        projectList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateCloseProjectButtonState();
            updateAddTaskButtonState();
            updateReportButtonState();
            refreshTasks();
        });
        
        taskList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateTaskDetails();
            updateDeleteTaskButtonState();
            updateCompleteTaskButtonState();
            updatePlanTaskButtonState();
            updateAssignTaskButtonState();
        });
        
        planningDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateWorkloadDisplay(newVal);
            } else {
                updateWorkloadDisplay(LocalDate.now());
            }
            updateAssignTaskButtonState();
        });
        
        updateCloseProjectButtonState();
        updateAddTaskButtonState();
        updateReportButtonState();
        updateDeleteTaskButtonState();
        updateCompleteTaskButtonState();
        updatePlanTaskButtonState();
        updateAssignTaskButtonState();
        updateWorkloadDisplay(planningDatePicker.getValue());
    }

    private HBox buildProjectButtons() {
        Button addProject = new Button("Add Project");
        addProject.setOnAction(e -> onAddProject());

        closeProjectButton.setOnAction(e -> onCloseProject());
        closeProjectButton.setDisable(true);

        reportButton.setOnAction(e -> onGenerateReport());
        reportButton.setDisable(true);

        HBox box = new HBox(8, addProject, closeProjectButton, reportButton);
        return box;
    }

    private HBox buildTaskButtons() {
        addTaskButton.setOnAction(e -> onAddTask());
        addTaskButton.setDisable(true);

        completeTaskButton.setOnAction(e -> onCompleteTask());
        completeTaskButton.setDisable(true);

        planTaskButton.setOnAction(e -> onPlanTask());
        planTaskButton.setDisable(true);

        deleteTaskButton.setOnAction(e -> onDeleteTask());
        deleteTaskButton.setDisable(true);

        HBox box = new HBox(8, addTaskButton, completeTaskButton, planTaskButton, deleteTaskButton);
        return box;
    }

    private GridPane buildTaskDetailsPanel() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        taskNameField.setEditable(false);
        taskStatusField.setEditable(false);
        estimatedTimeField.setEditable(false);
        actualTimeField.setEditable(false);
        plannedDateField.setEditable(false);

        grid.add(new Label("Name:"), 0, 0);
        grid.add(taskNameField, 1, 0);
        grid.add(new Label("Status:"), 0, 1);
        grid.add(taskStatusField, 1, 1);
        grid.add(new Label("Estimated Time:"), 0, 2);
        grid.add(estimatedTimeField, 1, 2);
        grid.add(new Label("Actual Time:"), 0, 3);
        grid.add(actualTimeField, 1, 3);
        grid.add(new Label("Planned Date:"), 0, 4);
        grid.add(plannedDateField, 1, 4);

        taskNameField.setPrefWidth(200);
        taskStatusField.setPrefWidth(200);
        estimatedTimeField.setPrefWidth(200);
        actualTimeField.setPrefWidth(200);
        plannedDateField.setPrefWidth(200);

        return grid;
    }

    private VBox buildPlanningPanel() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-border-radius: 5;");

        Label titleLabel = new Label("Task Planning");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Select Date:"), 0, 0);
        grid.add(planningDatePicker, 1, 0);

        grid.add(new Label("Total Workload:"), 0, 1);
        grid.add(workloadLabel, 1, 1);

        workloadWarningLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        grid.add(workloadWarningLabel, 1, 2);

        assignTaskButton.setOnAction(e -> onAssignTaskToDate());
        assignTaskButton.setDisable(true);

        panel.getChildren().addAll(titleLabel, grid, assignTaskButton);
        return panel;
    }

    private void refreshProjects() {
        projects.setAll(binder.listProjects());
        updateCloseProjectButtonState();
        updateAddTaskButtonState();
        updateReportButtonState();
        refreshTasks();
    }

    private void updateCloseProjectButtonState() {
        Project selected = projectList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            closeProjectButton.setDisable(true);
        } else {
            boolean canClose = binder.canCloseProject(selected);
            closeProjectButton.setDisable(!canClose);
        }
    }

    private void refreshTasks() {
        Project selected = projectList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            tasks.setAll(binder.listTasks(selected));
        } else {
            tasks.clear();
        }
        updateCloseProjectButtonState();
        updateTaskDetails();
        updateDeleteTaskButtonState();
        updateCompleteTaskButtonState();
        updatePlanTaskButtonState();
        updateAssignTaskButtonState();
        
        if (planningDatePicker.getValue() != null) {
            updateWorkloadDisplay(planningDatePicker.getValue());
        }
    }

    private void updateTaskDetails() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            taskNameField.clear();
            taskStatusField.clear();
            estimatedTimeField.clear();
            actualTimeField.clear();
            plannedDateField.clear();
        } else {
            taskNameField.setText(selected.getName());
            taskStatusField.setText(selected.getStatus().toString());
            
            Duration estimated = selected.getEstimatedTime();
            estimatedTimeField.setText(estimated != null ? formatDuration(estimated) : "N/A");
            
            Duration actual = selected.getActualTime();
            actualTimeField.setText(actual != null ? formatDuration(actual) : "N/A");
            
            selected.getPlannedDate().ifPresentOrElse(
                date -> plannedDateField.setText(date.format(DateTimeFormatter.ISO_LOCAL_DATE)),
                () -> plannedDateField.setText("Not planned")
            );
        }
    }

    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        } else {
            return String.format("%dm", minutes);
        }
    }

    private void updateAddTaskButtonState() {
        Project selected = projectList.getSelectionModel().getSelectedItem();
        addTaskButton.setDisable(selected == null);
    }

    private void updateReportButtonState() {
        reportButton.setDisable(projects.isEmpty());
    }

    private void updateCompleteTaskButtonState() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            completeTaskButton.setDisable(true);
        } else {
            boolean canComplete = binder.canCompleteTask(selected);
            completeTaskButton.setDisable(!canComplete);
        }
    }

    private void updatePlanTaskButtonState() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            planTaskButton.setDisable(true);
        } else {
            boolean canPlan = binder.canPlanTask(selected);
            planTaskButton.setDisable(!canPlan);
        }
    }

    private void updateDeleteTaskButtonState() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            deleteTaskButton.setDisable(true);
        } else {
            boolean canDelete = binder.canDeleteTask(selected);
            deleteTaskButton.setDisable(!canDelete);
        }
    }

    private void updateAssignTaskButtonState() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null || planningDatePicker.getValue() == null) {
            assignTaskButton.setDisable(true);
        } else {
            boolean canAssign = binder.canPlanTask(selected);
            assignTaskButton.setDisable(!canAssign);
        }
    }

    private void updateWorkloadDisplay(LocalDate date) {
        if (date == null) {
            workloadLabel.setText("Workload: 0h 0m");
            workloadWarningLabel.setText("");
            return;
        }

        Duration workload = binder.computeWorkloadForDate(date);
        workloadLabel.setText("Workload: " + formatDuration(workload));

        Duration excess = binder.calculateExcess(workload, WORKLOAD_THRESHOLD);
        if (excess.compareTo(Duration.ZERO) > 0) {
            workloadWarningLabel.setText("⚠ Warning: Workload exceeds threshold by " + formatDuration(excess));
        } else {
            workloadWarningLabel.setText("");
        }
    }

    private void onAddProject() {
        new ProjectDialog().prompt().ifPresent(name -> {
            binder.createProject(name);
            refreshProjects();
        });
    }

    private void onAddTask() {
        Project project = projectList.getSelectionModel().getSelectedItem();
        if (project == null) {
            showError("No project selected", "Please select a project first before adding a task.");
            return;
        }

        new AddTaskDialog().prompt().ifPresent(result -> {
            Task task = binder.createTask(project, result.name(), result.estimated());
            if (task != null) {
                refreshTasks();
            }
        });
    }

    private void onCompleteTask() {
        Task task = taskList.getSelectionModel().getSelectedItem();
        if (task == null) {
            showError("No task selected", "Please select a task first before completing it.");
            return;
        }

        if (!binder.canCompleteTask(task)) {
            showError("Task already completed", "The selected task is already completed.");
            return;
        }

        new CompleteTaskDialog().prompt().ifPresent(actual -> {
            binder.completeTask(task, actual);
            refreshTasks();
        });
    }

    private void onPlanTask() {
        Task task = taskList.getSelectionModel().getSelectedItem();
        if (task == null) {
            showError("No task selected", "Please select a task first before planning it.");
            return;
        }

        if (!binder.canPlanTask(task)) {
            showError("Cannot plan completed task", "Completed tasks cannot be planned.");
            return;
        }

        new PlanTaskDialog().prompt().ifPresent(date -> {
            assignTaskToDate(task, date);
        });
    }

    private void onAssignTaskToDate() {
        Task task = taskList.getSelectionModel().getSelectedItem();
        LocalDate date = planningDatePicker.getValue();
        
        if (task == null) {
            showError("No task selected", "Please select a task first before assigning it to a date.");
            return;
        }
        if (date == null) {
            showError("No date selected", "Please select a date first.");
            return;
        }
        
        if (!binder.canPlanTask(task)) {
            showError("Cannot assign completed task", "Completed tasks cannot be assigned to dates.");
            return;
        }

        assignTaskToDate(task, date);
    }

    private void assignTaskToDate(Task task, LocalDate date) {
        Duration currentWorkload = binder.computeWorkloadForDate(date);
        Duration taskEstimated = task.getEstimatedTime();
        Duration newWorkload = binder.calculateNewWorkload(currentWorkload, taskEstimated);

        if (binder.exceedsWorkloadThreshold(currentWorkload, taskEstimated, WORKLOAD_THRESHOLD)) {
            Duration excess = binder.calculateExcess(newWorkload, WORKLOAD_THRESHOLD);
            Alert warning = new Alert(AlertType.WARNING);
            warning.setTitle("Workload Warning");
            warning.setHeaderText("Workload will exceed threshold");
            warning.setContentText(String.format(
                "Assigning this task will result in a workload of %s, " +
                "which exceeds the threshold of %s by %s.\n\n" +
                "Do you want to continue?",
                formatDuration(newWorkload),
                formatDuration(WORKLOAD_THRESHOLD),
                formatDuration(excess)
            ));
            
            warning.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    performTaskAssignment(task, date);
                }
            });
        } else {
            performTaskAssignment(task, date);
        }
    }

    private void performTaskAssignment(Task task, LocalDate date) {
        try {
            binder.planTask(task, date);
            showInfo("Task '" + task.getName() + "' assigned to " + date);
            refreshTasks();
            updateWorkloadDisplay(date);
        } catch (Exception ex) {
            Alert errorAlert = new Alert(AlertType.ERROR);
            errorAlert.setTitle("Cannot Assign Task");
            errorAlert.setHeaderText("Unable to assign task");
            errorAlert.setContentText(ex.getMessage());
            errorAlert.showAndWait();
        }
    }

    private void onDeleteTask() {
        Project project = projectList.getSelectionModel().getSelectedItem();
        Task task = taskList.getSelectionModel().getSelectedItem();
        
        if (project == null) {
            showError("No project selected", "Please select a project first.");
            return;
        }
        if (task == null) {
            showError("No task selected", "Please select a task first before deleting it.");
            return;
        }
        
        if (!binder.canDeleteTask(task)) {
            showError("Cannot delete completed task", "Completed tasks cannot be deleted.");
            return;
        }

        // Confirmation dialog
        Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete Task");
        confirmDialog.setHeaderText("Delete Task: " + task.getName());
        confirmDialog.setContentText("Are you sure you want to delete this task? " +
                "This action can only be performed if the task is not completed.");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    binder.deleteTask(project, task);
                    refreshTasks();
                    showInfo("Task '" + task.getName() + "' has been deleted.");
                } catch (Exception ex) {
                    Alert errorAlert = new Alert(AlertType.ERROR);
                    errorAlert.setTitle("Cannot Delete Task");
                    errorAlert.setHeaderText("Unable to delete task");
                    errorAlert.setContentText(ex.getMessage());
                    errorAlert.showAndWait();
                }
            }
        });
    }

    private void onCloseProject() {
        Project project = projectList.getSelectionModel().getSelectedItem();
        if (project == null) {
            showError("No project selected", "Please select a project first before closing it.");
            return;
        }

        Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
        confirmDialog.setTitle("Close Project");
        confirmDialog.setHeaderText("Close Project: " + project.getName());
        confirmDialog.setContentText("Are you sure you want to close this project? " +
                "This action can only be performed if all tasks are completed.");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    binder.closeProject(project);
                    refreshProjects();
                    showInfo("Project '" + project.getName() + "' has been closed.");
                } catch (Exception ex) {
                    // Error handling is done in binder, but show user-friendly message
                    Alert errorAlert = new Alert(AlertType.ERROR);
                    errorAlert.setTitle("Cannot Close Project");
                    errorAlert.setHeaderText("Unable to close project");
                    errorAlert.setContentText(ex.getMessage());
                    errorAlert.showAndWait();
                }
            }
        });
    }

    private void onGenerateReport() {
        List<Project> projects = binder.listProjects();
        if (projects.isEmpty()) {
            showError("No projects available", "Please create at least one project before generating a report.");
            return;
        }
        
        // Get the current stage
        Stage stage = (Stage) getScene().getWindow();
        ReportDialog reportDialog = new ReportDialog(binder, projects, stage);
        reportDialog.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

