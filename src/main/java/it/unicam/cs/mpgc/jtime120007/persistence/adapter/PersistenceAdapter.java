package it.unicam.cs.mpgc.jtime120007.persistence.adapter;

import java.util.Map;

/**
 * @param <T> domain entity type
 */
public interface PersistenceAdapter<T> {

    void save(Map<String, T> idEntityMap);

    Map<String, T> load();
}
