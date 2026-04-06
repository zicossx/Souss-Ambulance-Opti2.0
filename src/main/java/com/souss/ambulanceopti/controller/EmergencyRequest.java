package com.souss.ambulanceopti.controller;

import java.math.BigDecimal;
import java.util.UUID;

public class EmergencyRequest {
    private UUID patientId;
    private BigDecimal latitude;
    private BigDecimal longitude;

    public EmergencyRequest() {
    }

    public EmergencyRequest(UUID patientId, BigDecimal latitude, BigDecimal longitude) {
        this.patientId = patientId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
}
