package com.crimemanagement.store;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves one Java object list from a separate .ser file.
 * T is Criminal, Case or CaseAssignment.
 */
public class SerializationStore<T extends Serializable> {
    private final Path filePath;

    public SerializationStore(String fileName) {
        Path dataDirectory = Paths.get("data");
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException exception) {
            throw new RuntimeException("Could not create data directory", exception);
        }
        this.filePath = dataDirectory.resolve(fileName);
    }

    public synchronized List<T> load() {
        if (!Files.exists(filePath)) {
            return new ArrayList<T>();
        }
        try (ObjectInputStream input =
                     new ObjectInputStream(new BufferedInputStream(new FileInputStream(filePath.toFile())))) {
            Object object = input.readObject();
            if (object instanceof List<?>) {
                @SuppressWarnings("unchecked")
                List<T> records = (List<T>) object;
                return records;
            }
            throw new IOException("Expected a serialized record list");
        } catch (Exception exception) {
            throw new RuntimeException("Could not read " + filePath, exception);
        }
    }

    public synchronized void save(List<T> records) {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(filePath.toFile())))) {
            output.writeObject(records);
        } catch (IOException exception) {
            throw new RuntimeException("Could not save " + filePath, exception);
        }
    }
}
