package com.crimemanagement.model;

import java.io.Serializable;

/**
 * Link entity: each row assigns one criminal to one case.
 */
public class CaseAssignment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String assignmentId;
    private String criminalId;
    private String caseId;
    private Date assignedDate;
    private String role;
    private String officerName;
    private AssignmentStatus status;

    public CaseAssignment() {}

    public CaseAssignment(String assignmentId, String criminalId, String caseId,
                          Date assignedDate, String role) {
        this(assignmentId, criminalId, caseId, assignedDate, role, "", AssignmentStatus.ASSIGNED);
    }

    public CaseAssignment(String assignmentId, String criminalId, String caseId,
                          Date assignedDate, String role, String officerName,
                          AssignmentStatus status) {
        this.assignmentId = assignmentId;
        this.criminalId = criminalId;
        this.caseId = caseId;
        this.assignedDate = assignedDate;
        this.role = role;
        this.officerName = officerName;
        this.status = status;
    }

    public String getAssignmentId() { return assignmentId; }
    public void setAssignmentId(String assignmentId) { this.assignmentId = assignmentId; }
    public String getCriminalId() { return criminalId; }
    public void setCriminalId(String criminalId) { this.criminalId = criminalId; }
    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }
    public Date getAssignedDate() { return assignedDate; }
    public void setAssignedDate(Date assignedDate) { this.assignedDate = assignedDate; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getOfficerName() { return officerName; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }
    public AssignmentStatus getStatus() { return status; }
    public void setStatus(AssignmentStatus status) { this.status = status; }
}
