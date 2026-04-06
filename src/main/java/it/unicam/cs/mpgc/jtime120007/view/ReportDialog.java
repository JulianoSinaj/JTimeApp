package it.unicam.cs.mpgc.jtime120007.view;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.service.dto.ProjectReportDTO;
import it.unicam.cs.mpgc.jtime120007.service.dto.TaskReportDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportDialog {

    private final ViewControllerBinder binder;
    private final List<Project> allProjects;
    private final Stage parentStage;

    private ComboBox<Project> projectComboBox;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private TableView<TaskReportRow> reportTable;
    private Label projectInfoLabel;
    private ProjectReportDTO currentReport;

    public static class TaskReportRow {
        private final String taskName;
        private final String status;
        private final String estimatedTime;
        private final String actualTime;

        public TaskReportRow(TaskReportDTO dto) {
            this.taskName = dto.getTaskName();
            this.status = dto.getStatus().toString();
            this.estimatedTime = formatDuration(dto.getEstimatedTime());
            this.actualTime = formatDuration(dto.getActualTime());
        }

        private static String formatDuration(Duration duration) {
            if (duration == null) {
                return "N/A";
            }
            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            if (hours > 0) {
                return String.format("%dh %dm", hours, minutes);
            } else {
                return String.format("%dm", minutes);
            }
        }

        public String getTaskName() {
            return taskName;
        }

        public String getStatus() {
            return status;
        }

        public String getEstimatedTime() {
            return estimatedTime;
        }

        public String getActualTime() {
            return actualTime;
        }
    }

    public ReportDialog(ViewControllerBinder binder, List<Project> projects, Stage parentStage) {
        this.binder = binder;
        this.allProjects = projects;
        this.parentStage = parentStage;
    }

    public void show() {
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Generate Report");
        dialogStage.initOwner(parentStage);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        VBox filterPane = buildFilterPane();
        root.setTop(filterPane);

        reportTable = buildReportTable();
        root.setCenter(reportTable);

        VBox bottomPane = buildBottomPane();
        root.setBottom(bottomPane);

        javafx.scene.Scene scene = new javafx.scene.Scene(root, 800, 600);
        dialogStage.setScene(scene);
        dialogStage.show();
    }

    private VBox buildFilterPane() {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(0, 0, 15, 0));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Project:"), 0, 0);
        projectComboBox = new ComboBox<>(FXCollections.observableArrayList(allProjects));
        projectComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<Project>() {
            @Override
            protected void updateItem(Project project, boolean empty) {
                super.updateItem(project, empty);
                if (empty || project == null) {
                    setText(null);
                } else {
                    setText(project.getName());
                }
            }
        });
        projectComboBox.setButtonCell(new javafx.scene.control.ListCell<Project>() {
            @Override
            protected void updateItem(Project project, boolean empty) {
                super.updateItem(project, empty);
                if (empty || project == null) {
                    setText(null);
                } else {
                    setText(project.getName());
                }
            }
        });
        projectComboBox.setPrefWidth(200);
        grid.add(projectComboBox, 1, 0);

        grid.add(new Label("Start Date:"), 0, 1);
        startDatePicker = new DatePicker();
        startDatePicker.setPrefWidth(200);
        grid.add(startDatePicker, 1, 1);

        grid.add(new Label("End Date:"), 0, 2);
        endDatePicker = new DatePicker();
        endDatePicker.setPrefWidth(200);
        grid.add(endDatePicker, 1, 2);

        Button generateButton = new Button("Generate Report");
        generateButton.setOnAction(e -> generateReport());
        grid.add(generateButton, 2, 0);

        pane.getChildren().add(grid);
        return pane;
    }

    private TableView<TaskReportRow> buildReportTable() {
        TableView<TaskReportRow> table = new TableView<>();
        table.setPlaceholder(new Label("No report generated yet.\nSelect a project and click 'Generate Report'."));

        TableColumn<TaskReportRow, String> nameCol = new TableColumn<>("Task Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("taskName"));
        nameCol.setPrefWidth(200);

        TableColumn<TaskReportRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<TaskReportRow, String> estimatedCol = new TableColumn<>("Estimated Time");
        estimatedCol.setCellValueFactory(new PropertyValueFactory<>("estimatedTime"));
        estimatedCol.setPrefWidth(150);

        TableColumn<TaskReportRow, String> actualCol = new TableColumn<>("Actual Time");
        actualCol.setCellValueFactory(new PropertyValueFactory<>("actualTime"));
        actualCol.setPrefWidth(150);

        @SuppressWarnings("unchecked")
        TableColumn<TaskReportRow, String>[] columns = new TableColumn[] { nameCol, statusCol, estimatedCol, actualCol };
        table.getColumns().addAll(columns);
        return table;
    }

    private Button exportTextButton;
    private Button exportCsvButton;

    private VBox buildBottomPane() {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(15, 0, 0, 0));

        projectInfoLabel = new Label("Select a project and generate a report");
        pane.getChildren().add(projectInfoLabel);

        HBox buttonBox = new HBox(10);
        exportTextButton = new Button("Export to Text");
        exportTextButton.setOnAction(e -> exportToText());
        exportTextButton.setDisable(true);

        exportCsvButton = new Button("Export to CSV");
        exportCsvButton.setOnAction(e -> exportToCsv());
        exportCsvButton.setDisable(true);

        buttonBox.getChildren().addAll(exportTextButton, exportCsvButton);
        pane.getChildren().add(buttonBox);

        return pane;
    }

    private void generateReport() {
        Project selectedProject = projectComboBox.getValue();
        if (selectedProject == null) {
            showError("Please select a project.");
            return;
        }

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            showError("Start date must be on or before end date.");
            return;
        }

        if (startDate != null && endDate != null) {
            currentReport = binder.generateDateRangeReport(selectedProject, startDate, endDate);
        } else {
            currentReport = binder.generateProjectReport(selectedProject);
        }

        if (currentReport == null) {
            showError("Failed to generate report.");
            return;
        }

        ObservableList<TaskReportRow> rows = FXCollections.observableArrayList();
        for (TaskReportDTO task : currentReport.getTasks()) {
            rows.add(new TaskReportRow(task));
        }
        reportTable.setItems(rows);

        updateProjectInfo();
        enableExportButtons(true);
    }

    private void updateProjectInfo() {
        if (currentReport == null) {
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("Project: ").append(currentReport.getProjectName());
        info.append(" | Status: ").append(currentReport.getProjectStatus());
        info.append(" | Created: ").append(currentReport.getCreationDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        
        if (currentReport.getCompletionDate() != null) {
            info.append(" | Completed: ").append(currentReport.getCompletionDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
        
        if (currentReport.isDateRangeReport()) {
            info.append(" | Date Range: ").append(currentReport.getStartDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            info.append(" to ").append(currentReport.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
        
        info.append(" | Tasks: ").append(currentReport.getTasks().size());
        
        projectInfoLabel.setText(info.toString());
    }

    private void enableExportButtons(boolean enable) {
        if (exportTextButton != null) {
            exportTextButton.setDisable(!enable);
        }
        if (exportCsvButton != null) {
            exportCsvButton.setDisable(!enable);
        }
    }

    private void exportToText() {
        if (currentReport == null) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Report to Text");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("report_" + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) + ".txt");

        File file = fileChooser.showSaveDialog(parentStage);
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writeTextReport(writer);
                showInfo("Report exported successfully to " + file.getName());
            } catch (IOException ex) {
                showError("Failed to export report: " + ex.getMessage());
            }
        }
    }

    private void exportToCsv() {
        if (currentReport == null) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Report to CSV");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("report_" + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) + ".csv");

        File file = fileChooser.showSaveDialog(parentStage);
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writeCsvReport(writer);
                showInfo("Report exported successfully to " + file.getName());
            } catch (IOException ex) {
                showError("Failed to export report: " + ex.getMessage());
            }
        }
    }

    private void writeTextReport(PrintWriter writer) {
        writer.println("=".repeat(60));
        writer.println("PROJECT REPORT");
        writer.println("=".repeat(60));
        writer.println();
        writer.println("Project: " + currentReport.getProjectName());
        writer.println("Status: " + currentReport.getProjectStatus());
        writer.println("Created: " + currentReport.getCreationDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        
        if (currentReport.getCompletionDate() != null) {
            writer.println("Completed: " + currentReport.getCompletionDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
        
        if (currentReport.isDateRangeReport()) {
            writer.println("Date Range: " + currentReport.getStartDate().format(DateTimeFormatter.ISO_LOCAL_DATE) +
                          " to " + currentReport.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
        
        writer.println();
        writer.println("-".repeat(60));
        writer.println("TASKS");
        writer.println("-".repeat(60));
        writer.printf("%-30s %-12s %-15s %-15s%n", "Task Name", "Status", "Estimated", "Actual");
        writer.println("-".repeat(60));
        
        for (TaskReportDTO task : currentReport.getTasks()) {
            String estimated = formatDuration(task.getEstimatedTime());
            String actual = formatDuration(task.getActualTime());
            writer.printf("%-30s %-12s %-15s %-15s%n",
                task.getTaskName(),
                task.getStatus(),
                estimated,
                actual
            );
        }
        
        writer.println("-".repeat(60));
        writer.println("Total Tasks: " + currentReport.getTasks().size());
    }

    private void writeCsvReport(PrintWriter writer) {
        // Write header
        writer.println("Task Name,Status,Estimated Time,Actual Time");
        
        // Write data rows
        for (TaskReportDTO task : currentReport.getTasks()) {
            String estimated = formatDuration(task.getEstimatedTime());
            String actual = formatDuration(task.getActualTime());
            writer.printf("%s,%s,%s,%s%n",
                escapeCsv(task.getTaskName()),
                task.getStatus(),
                escapeCsv(estimated),
                escapeCsv(actual)
            );
        }
    }

    private String formatDuration(Duration duration) {
        if (duration == null) {
            return "N/A";
        }
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        } else {
            return String.format("%dm", minutes);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
