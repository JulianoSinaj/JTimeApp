package it.unicam.cs.mpgc.jtime120007.persistence.repository;

import it.unicam.cs.mpgc.jtime120007.model.task.Task;
import it.unicam.cs.mpgc.jtime120007.persistence.adapter.PersistenceAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class InMemoryTaskRepository implements TaskRepository {

    private final Map<String, Task> store = new HashMap<>();
    private final PersistenceAdapter<Task> persistenceAdapter;

    public InMemoryTaskRepository() {
        this(null);
    }

    public InMemoryTaskRepository(PersistenceAdapter<Task> persistenceAdapter) {
        this.persistenceAdapter = persistenceAdapter;
        if (persistenceAdapter != null) {
            Map<String, Task> loaded = persistenceAdapter.load();
            store.putAll(loaded);
        }
    }

    @Override
    public Task create(Task entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        String id = UUID.randomUUID().toString();
        store.put(id, entity);
        persist();
        return entity;
    }

    @Override
    public Optional<Task> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Task update(Task entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        store.entrySet().stream()
                .filter(e -> e.getValue() == entity)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        persist();
        return entity;
    }

    @Override
    public boolean deleteById(String id) {
        boolean removed = store.remove(id) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    private void persist() {
        if (persistenceAdapter != null) {
            persistenceAdapter.save(new HashMap<>(store));
        }
    }
}
