package it.unicam.cs.mpgc.jtime120007.persistence.serialization;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class FilePersistenceStrategy implements PersistenceStrategy {

    private final Path file;

    public FilePersistenceStrategy(Path file) {
        this.file = Objects.requireNonNull(file, "file must not be null");
    }

    @Override
    public void save(Object data) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream os = Files.newOutputStream(file);
                 ObjectOutputStream oos = new ObjectOutputStream(os)) {
                oos.writeObject(data);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save data to " + file, ex);
        }
    }

    @Override
    public Object load() {
        if (!Files.exists(file)) {
            return null;
        }
        try (InputStream is = Files.newInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(is)) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            System.err.println("Warning: failed to load data from " + file + " (" + ex.getClass().getSimpleName() + ")");
            return null;
        }
    }
}

