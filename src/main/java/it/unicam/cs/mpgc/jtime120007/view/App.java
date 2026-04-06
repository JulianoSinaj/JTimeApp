package it.unicam.cs.mpgc.jtime120007.view;

import it.unicam.cs.mpgc.jtime120007.controller.PlanningController;
import it.unicam.cs.mpgc.jtime120007.controller.PlanningOperations;
import it.unicam.cs.mpgc.jtime120007.controller.ProjectController;
import it.unicam.cs.mpgc.jtime120007.controller.ProjectOperations;
import it.unicam.cs.mpgc.jtime120007.controller.ReportController;
import it.unicam.cs.mpgc.jtime120007.controller.ReportOperations;
import it.unicam.cs.mpgc.jtime120007.controller.TaskController;
import it.unicam.cs.mpgc.jtime120007.controller.TaskOperations;
import it.unicam.cs.mpgc.jtime120007.model.planning.BasicPlanning;
import it.unicam.cs.mpgc.jtime120007.model.planning.Planning;
import it.unicam.cs.mpgc.jtime120007.model.project.BasicProject;
import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.BasicTask;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.persistence.adapter.MapBasedPersistenceAdapter;
import it.unicam.cs.mpgc.jtime120007.persistence.adapter.PersistenceAdapter;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.InMemoryProjectRepository;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.InMemoryTaskRepository;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.ProjectRepository;
import it.unicam.cs.mpgc.jtime120007.persistence.repository.TaskRepository;
import it.unicam.cs.mpgc.jtime120007.persistence.serialization.FilePersistenceStrategy;
import it.unicam.cs.mpgc.jtime120007.persistence.serialization.PersistenceStrategy;
import it.unicam.cs.mpgc.jtime120007.service.ProjectClosure;
import it.unicam.cs.mpgc.jtime120007.service.ReportBuilder;
import it.unicam.cs.mpgc.jtime120007.service.TaskScheduling;
import it.unicam.cs.mpgc.jtime120007.service.TaskCompletion;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.function.BiConsumer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        // Optional persistence location
        Path baseDir = Paths.get(System.getProperty("jtime.data.dir", "data"));
        PersistenceStrategy projectStrategy = new FilePersistenceStrategy(baseDir.resolve("projects.ser"));
        PersistenceStrategy taskStrategy = new FilePersistenceStrategy(baseDir.resolve("tasks.ser"));

        // Persistence adapters
        PersistenceAdapter<Project> projectAdapter = new MapBasedPersistenceAdapter<>(projectStrategy, Project.class);
        PersistenceAdapter<Task> taskAdapter = new MapBasedPersistenceAdapter<>(taskStrategy, Task.class);

        // Repositories
        ProjectRepository projectRepository = new InMemoryProjectRepository(projectAdapter);
        TaskRepository taskRepository = new InMemoryTaskRepository(taskAdapter);

        // Factories and strategies
        java.util.function.Function<String, Project> projectFactory = BasicProject::new;
        java.util.function.BiFunction<String, Duration, Task> taskFactory = BasicTask::new;
        BiConsumer<Project, Task> taskAdder = Project::addTask;

        // Services
        ProjectClosure projectClosure = new ProjectClosure();
        TaskCompletion taskCompletion = new TaskCompletion();
        Planning planning = new BasicPlanning();
        TaskScheduling taskScheduling = new TaskScheduling(planning);
        ReportBuilder reportBuilder = new ReportBuilder();

        // Controllers
        ProjectController projectController = new ProjectOperations(projectRepository, projectFactory, taskAdder,
                projectClosure);
        TaskController taskController = new TaskOperations(taskRepository, taskFactory, taskAdder, taskCompletion);
        PlanningController planningController = new PlanningOperations(taskScheduling);
        ReportController reportController = new ReportOperations(reportBuilder);

        ViewControllerBinder binder = new ViewControllerBinder(
                projectController, taskController, planningController, planning, reportController,
                System.out::println);

        // View
        MainView root = new MainView(binder);
        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("JTime");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
