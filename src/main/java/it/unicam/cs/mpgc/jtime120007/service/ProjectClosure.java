package it.unicam.cs.mpgc.jtime120007.service;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.util.List;
import java.util.Objects;

public class ProjectClosure {

    /**
     * @param project project to close
     * @throws ProjectValidationException if the project cannot be closed
     */
    public void closeProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");

        if (project.getStatus() == Project.Status.COMPLETED) {
            throw new ProjectValidationException(
                "Project '" + project.getName() + "' is already completed"
            );
        }

        List<Task> activeTasks = project.getActiveTasks();
        if (!activeTasks.isEmpty()) {
            StringBuilder message = new StringBuilder();
            message.append("Cannot close project '").append(project.getName())
                   .append("': ").append(activeTasks.size())
                   .append(" incomplete task(s) remain");
            
            if (activeTasks.size() <= 5) {
                message.append(": ");
                for (int i = 0; i < activeTasks.size(); i++) {
                    if (i > 0) {
                        message.append(", ");
                    }
                    message.append("'").append(activeTasks.get(i).getName()).append("'");
                }
            }
            
            throw new ProjectValidationException(message.toString());
        }

        project.closeProject();
    }

    public boolean canCloseProject(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        
        if (project.getStatus() == Project.Status.COMPLETED) {
            return false;
        }
        
        return project.getActiveTasks().isEmpty();
    }
}
