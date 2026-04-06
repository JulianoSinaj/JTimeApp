package it.unicam.cs.mpgc.jtime120007.persistence.repository;

import it.unicam.cs.mpgc.jtime120007.model.project.Project;
import it.unicam.cs.mpgc.jtime120007.persistence.adapter.PersistenceAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class InMemoryProjectRepository implements ProjectRepository {

    private final Map<String, Project> store = new HashMap<>();
    private final PersistenceAdapter<Project> persistenceAdapter;

    public InMemoryProjectRepository() {
        this(null);
    }

    public InMemoryProjectRepository(PersistenceAdapter<Project> persistenceAdapter) {
        this.persistenceAdapter = persistenceAdapter;
        if (persistenceAdapter != null) {
            Map<String, Project> loaded = persistenceAdapter.load();
            store.putAll(loaded);
        }
    }

    @Override
    public Project create(Project entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        String id = UUID.randomUUID().toString();
        store.put(id, entity);
        persist();
        return entity;
    }

    @Override
    public Optional<Project> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Project> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Project update(Project entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        String key = store.entrySet().stream()
                .filter(e -> e.getValue() == entity)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseGet(() -> UUID.randomUUID().toString());
        store.put(key, entity);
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

