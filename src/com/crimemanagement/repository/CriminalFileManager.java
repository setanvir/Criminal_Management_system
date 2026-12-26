package com.crimemanagement.repository;

import com.crimemanagement.model.Criminal;
import com.crimemanagement.store.SerializationStore;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CriminalFileManager extends ObjectFileManager<Criminal> {
    public CriminalFileManager() {
        super("criminals.dat");
        migrateLegacyFile();
    }

    private void migrateLegacyFile() {
        if (Files.exists(filePath)) return;
        List<Criminal> records = new ArrayList<Criminal>();
        if (Files.exists(filePath.resolveSibling("criminals.ser"))) {
            records = new SerializationStore<Criminal>("criminals.ser").load();
        }
        save(records);
    }
}
