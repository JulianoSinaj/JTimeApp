package it.unicam.cs.mpgc.jtime120007.persistence.adapter;

import it.unicam.cs.mpgc.jtime120007.persistence.serialization.PersistenceStrategy;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @param <T> domain entity type
 */
public class MapBasedPersistenceAdapter<T> implements PersistenceAdapter<T> {

    private final PersistenceStrategy persistenceStrategy;
    private final Class<T> entityType;

    public MapBasedPersistenceAdapter(PersistenceStrategy persistenceStrategy, Class<T> entityType) {
        this.persistenceStrategy = persistenceStrategy;
        this.entityType = Objects.requireNonNull(entityType, "entityType must not be null");
    }

    @Override
    public void save(Map<String, T> idEntityMap) {
        Objects.requireNonNull(idEntityMap, "idEntityMap must not be null");
        if (persistenceStrategy == null) {
            return;
        }
        persistenceStrategy.save(new HashMap<>(idEntityMap));
    }

    @Override
    public Map<String, T> load() {
        if (persistenceStrategy == null) {
            return new HashMap<>();
        }
        Object snapshot = persistenceStrategy.load();
        if (snapshot instanceof Map<?, ?> map) {
            Map<String, T> result = new HashMap<>();
            map.forEach((k, v) -> {
                if (k instanceof String key && entityType.isInstance(v)) {
                    result.put(key, entityType.cast(v));
                }
            });
            return result;
        }
        return new HashMap<>();
    }
}
