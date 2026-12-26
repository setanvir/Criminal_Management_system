package com.crimemanagement.repository;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class ObjectFileManager<T extends Serializable> {
    protected final Path filePath;

    protected ObjectFileManager(String fileName) {
        Path dataDirectory = Paths.get("data");
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create the data folder.", exception);
        }
        filePath = dataDirectory.resolve(fileName);
    }

    public synchronized List<T> load() {
        if (!Files.exists(filePath)) {
            save(new ArrayList<T>());
            return new ArrayList<T>();
        }
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath.toFile())))) {
            Object value = input.readObject();
            if (!(value instanceof List<?>)) {
                throw new IOException("The data file does not contain a record list.");
            }
            List<?> values = (List<?>) value;
            List<T> records = new ArrayList<T>(values.size());
            for (Object record : values) {
                @SuppressWarnings("unchecked")
                T typedRecord = (T) record;
                records.add(typedRecord);
            }
            return records;
        } catch (IOException | ClassNotFoundException | ClassCastException exception) {
            throw new IllegalStateException("Could not read " + filePath + ".", exception);
        }
    }

    public synchronized void save(List<T> records) {
        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath.toFile())))) {
            output.writeObject(new ArrayList<T>(records));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save " + filePath + ".", exception);
        }
    }
}
