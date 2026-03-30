package com.souss.ambulanceopti.model;

public enum AmbulanceStatus {
    AVAILABLE,
    ON_MISSION,
    MAINTENANCE,
    OUT_OF_SERVICE;

    public static AmbulanceStatus fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        return AmbulanceStatus.valueOf(value.toUpperCase());
    }

    public String toDbValue() {
        return name().toLowerCase();
    }
}
