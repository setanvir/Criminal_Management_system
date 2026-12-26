package com.crimemanagement.model;

import java.io.Serializable;

public enum CaseStatus implements Serializable {
    OPEN("Open"),
    UNDER_INVESTIGATION("Under Investigation"),
    CLOSED("Closed");

    private final String label;

    CaseStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static CaseStatus fromLegacy(CaseStatus status) {
        return status == null ? OPEN : status;
    }

    @Override
    public String toString() {
        return label;
    }
}
