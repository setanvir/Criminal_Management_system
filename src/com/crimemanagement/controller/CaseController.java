package com.crimemanagement.controller;

import com.crimemanagement.model.CaseAssignment;
import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.repository.AssignmentFileManager;
import com.crimemanagement.repository.CaseFileManager;
import com.crimemanagement.util.ValidationUtil;

import java.util.List;

public class CaseController {
    private final CaseFileManager cases;
    private final AssignmentFileManager assignments;

    public CaseController(CaseFileManager cases, AssignmentFileManager assignments) {
        this.cases = cases;
        this.assignments = assignments;
    }

    public List<CaseRecord> getAll() {
        return cases.load();
    }

    public void add(CaseRecord record) {
        List<CaseRecord> records = cases.load();
        ensureUniqueId(records, record.getCaseId());
        records.add(record);
        cases.save(records);
    }

    public void update(String originalId, CaseRecord updated) {
        List<CaseRecord> records = cases.load();
        int index = indexOf(records, originalId);
        if (index < 0) throw new IllegalArgumentException("The selected case no longer exists.");
        if (!originalId.equalsIgnoreCase(updated.getCaseId())) {
            ensureUniqueId(records, updated.getCaseId());
        }
        updated.setCaseId(originalId);
        records.set(index, updated);
        cases.save(records);
    }

    public void delete(String caseId) {
        for (CaseAssignment assignment : assignments.load()) {
            if (caseId.equals(assignment.getCaseId())) {
                throw new IllegalArgumentException("Remove linked assignments before deleting this case.");
            }
        }
        List<CaseRecord> records = cases.load();
        records.removeIf(record -> caseId.equals(record.getCaseId()));
        cases.save(records);
    }

    private static void ensureUniqueId(List<CaseRecord> records, String id) {
        String requiredId = ValidationUtil.required(id, "Case ID");
        for (CaseRecord record : records) {
            if (requiredId.equalsIgnoreCase(record.getCaseId())) {
                throw new IllegalArgumentException("That Case ID already exists.");
            }
        }
    }

    private static int indexOf(List<CaseRecord> records, String id) {
        for (int i = 0; i < records.size(); i++) {
            if (id.equals(records.get(i).getCaseId())) return i;
        }
        return -1;
    }
}
