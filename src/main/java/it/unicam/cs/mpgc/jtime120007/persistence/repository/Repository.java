package it.unicam.cs.mpgc.jtime120007.persistence.repository;

import java.util.List;
import java.util.Optional;

/**
 * @param <T> entity type
 */
public interface Repository<T> {

    T create(T entity);

    Optional<T> findById(String id);

    List<T> findAll();

    T update(T entity);

    boolean deleteById(String id);
}

