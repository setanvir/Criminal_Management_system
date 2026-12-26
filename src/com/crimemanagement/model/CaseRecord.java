package com.crimemanagement.model;

import java.io.Serializable;

public class CaseRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String caseId;
    private String title;
    private CrimeType crimeType;
    private String description;
    private String location;
    private CaseStatus status;
    private Date openingDate;
    private Date closingDate;
    private String assignedOfficer;

    public CaseRecord(String caseId, String title, CrimeType crimeType,
                      String description, String location, CaseStatus status,
                      Date openingDate, Date closingDate, String assignedOfficer) {
        this.caseId = caseId;
        this.title = title;
        this.crimeType = crimeType;
        this.description = description;
        this.location = location;
        this.status = status;
        this.openingDate = openingDate;
        this.closingDate = closingDate;
        this.assignedOfficer = assignedOfficer;
    }

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public CrimeType getCrimeType() { return crimeType; }
    public void setCrimeType(CrimeType crimeType) { this.crimeType = crimeType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public CaseStatus getStatus() { return status; }
    public void setStatus(CaseStatus status) { this.status = status; }
    public Date getOpeningDate() { return openingDate; }
    public void setOpeningDate(Date openingDate) { this.openingDate = openingDate; }
    public Date getClosingDate() { return closingDate; }
    public void setClosingDate(Date closingDate) { this.closingDate = closingDate; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(String assignedOfficer) { this.assignedOfficer = assignedOfficer; }
}
