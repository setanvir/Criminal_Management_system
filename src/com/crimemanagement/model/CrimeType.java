package com.crimemanagement.model;

import java.io.Serializable;

public enum CrimeType implements Serializable {
    THEFT("Theft"),
    ASSAULT("Assault"),
    FRAUD("Fraud"),
    MURDER("Murder"),
    CYBERCRIME("Cybercrime"),
    OTHER("Other");

    private final String label;

    CrimeType(String label) {
        this.label = label;
    }

    public static CrimeType fromLabel(String label) {
        for (CrimeType type : values()) {
            if (type.label.equalsIgnoreCase(label) || type.name().equalsIgnoreCase(label)) {
                return type;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return label;
    }
}
