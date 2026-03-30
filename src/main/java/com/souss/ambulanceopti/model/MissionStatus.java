package com.souss.ambulanceopti.model;

public enum MissionStatus {
    PENDING,
    DISPATCHED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public static MissionStatus fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        return MissionStatus.valueOf(value.toUpperCase());
    }

    public String toDbValue() {
        return name().toLowerCase();
    }
}
