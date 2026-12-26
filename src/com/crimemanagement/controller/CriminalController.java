package com.crimemanagement.controller;

import com.crimemanagement.model.Criminal;
import com.crimemanagement.model.CaseAssignment;
import com.crimemanagement.repository.AssignmentFileManager;
import com.crimemanagement.repository.CriminalFileManager;
import com.crimemanagement.util.ValidationUtil;

import java.util.List;

public class CriminalController {
    private final CriminalFileManager criminals;
    private final AssignmentFileManager assignments;

    public CriminalController(CriminalFileManager criminals, AssignmentFileManager assignments) {
        this.criminals = criminals;
        this.assignments = assignments;
    }

    public List<Criminal> getAll() {
        return criminals.load();
    }

    public void add(Criminal criminal) {
        List<Criminal> records = criminals.load();
        ensureUniqueId(records, criminal.getCriminalId());
        records.add(criminal);
        criminals.save(records);
    }

    public void update(String originalId, Criminal updated) {
        List<Criminal> records = criminals.load();
        int index = indexOf(records, originalId);
        if (index < 0) throw new IllegalArgumentException("The selected criminal no longer exists.");
        if (!originalId.equalsIgnoreCase(updated.getCriminalId())) {
            ensureUniqueId(records, updated.getCriminalId());
        }
        updated.setCriminalId(originalId);
        records.set(index, updated);
        criminals.save(records);
    }

    public void delete(String criminalId) {
        for (CaseAssignment assignment : assignments.load()) {
            if (criminalId.equals(assignment.getCriminalId())) {
                throw new IllegalArgumentException("Remove linked assignments before deleting this criminal.");
            }
        }
        List<Criminal> records = criminals.load();
        records.removeIf(record -> criminalId.equals(record.getCriminalId()));
        criminals.save(records);
    }

    private static void ensureUniqueId(List<Criminal> records, String id) {
        String requiredId = ValidationUtil.required(id, "Criminal ID");
        for (Criminal record : records) {
            if (requiredId.equalsIgnoreCase(record.getCriminalId())) {
                throw new IllegalArgumentException("That Criminal ID already exists.");
            }
        }
    }

    private static int indexOf(List<Criminal> records, String id) {
        for (int i = 0; i < records.size(); i++) {
            if (id.equals(records.get(i).getCriminalId())) return i;
        }
        return -1;
    }
}
