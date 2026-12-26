package com.crimemanagement.repository;

import com.crimemanagement.model.AssignmentStatus;
import com.crimemanagement.model.CaseAssignment;
import com.crimemanagement.store.SerializationStore;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class AssignmentFileManager extends ObjectFileManager<CaseAssignment> {
    public AssignmentFileManager() {
        super("assignments.dat");
        migrateLegacyFile();
    }

    private void migrateLegacyFile() {
        if (Files.exists(filePath)) return;
        List<CaseAssignment> records = new ArrayList<CaseAssignment>();
        if (Files.exists(filePath.resolveSibling("assignments.ser"))) {
            records = new SerializationStore<CaseAssignment>("assignments.ser").load();
            for (CaseAssignment record : records) {
                if (record.getOfficerName() == null) record.setOfficerName("");
                if (record.getStatus() == null) record.setStatus(AssignmentStatus.ASSIGNED);
            }
        }
        save(records);
    }

    @Override
    public synchronized List<CaseAssignment> load() {
        List<CaseAssignment> records = super.load();
        for (CaseAssignment record : records) {
            if (record.getOfficerName() == null) record.setOfficerName("");
            if (record.getStatus() == null) record.setStatus(AssignmentStatus.ASSIGNED);
        }
        return records;
    }
}
