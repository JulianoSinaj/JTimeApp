package it.unicam.cs.mpgc.jtime120007.persistence.serialization;

public interface PersistenceStrategy {

    void save(Object data);

    Object load();
}

