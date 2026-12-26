package com.crimemanagement.controller;

import com.crimemanagement.model.CaseAssignment;
import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.model.Criminal;
import com.crimemanagement.repository.AssignmentFileManager;
import com.crimemanagement.repository.CaseFileManager;
import com.crimemanagement.repository.CriminalFileManager;
import com.crimemanagement.util.ValidationUtil;

import java.util.List;

public class AssignmentController {
    private final AssignmentFileManager assignments;
    private final CriminalFileManager criminals;
    private final CaseFileManager cases;

    public AssignmentController(AssignmentFileManager assignments,
                                CriminalFileManager criminals,
                                CaseFileManager cases) {
        this.assignments = assignments;
        this.criminals = criminals;
        this.cases = cases;
    }

    public List<CaseAssignment> getAll() {
        return assignments.load();
    }

    public void add(CaseAssignment assignment) {
        List<CaseAssignment> records = assignments.load();
        ensureUniqueId(records, assignment.getAssignmentId());
        validateReferences(assignment);
        records.add(assignment);
        assignments.save(records);
    }

    public void update(String originalId, CaseAssignment updated) {
        List<CaseAssignment> records = assignments.load();
        int index = indexOf(records, originalId);
        if (index < 0) throw new IllegalArgumentException("The selected assignment no longer exists.");
        if (!originalId.equalsIgnoreCase(updated.getAssignmentId())) {
            ensureUniqueId(records, updated.getAssignmentId());
        }
        validateReferences(updated);
        updated.setAssignmentId(originalId);
        records.set(index, updated);
        assignments.save(records);
    }

    public void delete(String assignmentId) {
        List<CaseAssignment> records = assignments.load();
        records.removeIf(record -> assignmentId.equals(record.getAssignmentId()));
        assignments.save(records);
    }

    public List<Criminal> getCriminals() {
        return criminals.load();
    }

    public List<CaseRecord> getCases() {
        return cases.load();
    }

    private void validateReferences(CaseAssignment assignment) {
        boolean hasCriminal = false;
        for (Criminal criminal : criminals.load()) {
            if (criminal.getCriminalId().equals(assignment.getCriminalId())) {
                hasCriminal = true;
                break;
            }
        }
        if (!hasCriminal) throw new IllegalArgumentException("Choose an existing criminal.");

        boolean hasCase = false;
        for (CaseRecord record : cases.load()) {
            if (record.getCaseId().equals(assignment.getCaseId())) {
                hasCase = true;
                break;
            }
        }
        if (!hasCase) throw new IllegalArgumentException("Choose an existing case.");
    }

    private static void ensureUniqueId(List<CaseAssignment> records, String id) {
        String requiredId = ValidationUtil.required(id, "Assignment ID");
        for (CaseAssignment record : records) {
            if (requiredId.equalsIgnoreCase(record.getAssignmentId())) {
                throw new IllegalArgumentException("That Assignment ID already exists.");
            }
        }
    }

    private static int indexOf(List<CaseAssignment> records, String id) {
        for (int i = 0; i < records.size(); i++) {
            if (id.equals(records.get(i).getAssignmentId())) return i;
        }
        return -1;
    }
}
