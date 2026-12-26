package com.crimemanagement.model;

import java.io.Serializable;

public class Case implements Serializable {
    private static final long serialVersionUID = 1L;

    private String caseId;
    private String crimeType;
    private Date dateOfCrime;
    private String location;
    private String details;
    private CaseStatus status;

    public Case() {}

    public Case(String caseId, String crimeType, Date dateOfCrime,
                String location, String details, CaseStatus status) {
        this.caseId = caseId;
        this.crimeType = crimeType;
        this.dateOfCrime = dateOfCrime;
        this.location = location;
        this.details = details;
        this.status = status;
    }

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }
    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }
    public Date getDateOfCrime() { return dateOfCrime; }
    public void setDateOfCrime(Date dateOfCrime) { this.dateOfCrime = dateOfCrime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public CaseStatus getStatus() { return status; }
    public void setStatus(CaseStatus status) { this.status = status; }
}
