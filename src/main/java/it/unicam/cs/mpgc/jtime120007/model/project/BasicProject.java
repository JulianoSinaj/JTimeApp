package it.unicam.cs.mpgc.jtime120007.model.project;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class BasicProject implements Project, Serializable {

    private static final long serialVersionUID = 1L;

    private static final Map<Task, BasicProject> TASK_OWNERS = new IdentityHashMap<>();

    private final String id;
    private final String name;
    private final LocalDate creationDate;
    private final Set<Task> tasks = new LinkedHashSet<>();
    private Status status;
    private LocalDate completionDate;

    public BasicProject(String name) {
        this(UUID.randomUUID().toString(), name, LocalDate.now());
    }

    public BasicProject(String id, String name, LocalDate creationDate) {
        this.id = requireText(id, "id");
        this.name = requireName(name);
        this.creationDate = Objects.requireNonNull(creationDate, "creationDate must not be null");
        this.status = Status.ACTIVE;
        this.completionDate = null;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public LocalDate getCreationDate() {
        return creationDate;
    }

    @Override
    public Optional<LocalDate> getCompletionDate() {
        return Optional.ofNullable(completionDate);
    }

    /**
     * @param task task to add
     * @throws IllegalStateException    if the project is closed
     * @throws IllegalArgumentException if the task is already owned elsewhere
     */
    public void addTask(Task task) {
        ensureOpen();
        Objects.requireNonNull(task, "task must not be null");
        synchronized (TASK_OWNERS) {
            BasicProject currentOwner = TASK_OWNERS.get(task);
            if (currentOwner != null && currentOwner != this) {
                throw new IllegalArgumentException("Task already belongs to another project");
            }
            if (tasks.contains(task)) {
                throw new IllegalArgumentException("Task already added to this project");
            }
            tasks.add(task);
            TASK_OWNERS.put(task, this);
        }
    }

    /**
     * @param task task to remove
     * @throws IllegalStateException if the project is closed
     */
    public void removeTask(Task task) {
        ensureOpen();
        Objects.requireNonNull(task, "task must not be null");
        synchronized (TASK_OWNERS) {
            if (tasks.remove(task)) {
                TASK_OWNERS.remove(task);
            }
        }
    }

    /**
     * @throws IllegalStateException if the project has incomplete tasks
     */
    @Override
    public void closeProject() {
        if (status == Status.ACTIVE) {
            if (!getActiveTasks().isEmpty()) {
                throw new IllegalStateException(
                        "Cannot close project: " + getActiveTasks().size() + " incomplete task(s) remain");
            }
            this.status = Status.COMPLETED;
            this.completionDate = LocalDate.now();
        }
    }

    @Override
    public List<Task> getTasks() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    @Override
    public List<Task> getActiveTasks() {
        return tasks.stream()
                .filter(task -> !task.isCompleted())
                .toList();
    }

    @Override
    public List<Task> getCompletedTasks() {
        return tasks.stream()
                .filter(Task::isCompleted)
                .toList();
    }

    @Override
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BasicProject)) {
            return false;
        }
        BasicProject that = (BasicProject) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private void ensureOpen() {
        if (status == Status.COMPLETED) {
            throw new IllegalStateException("Project is closed");
        }
    }

    private static String requireName(String value) {
        Objects.requireNonNull(value, "name must not be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be empty");
        }
        return value;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value;
    }
}
