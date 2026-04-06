package com.souss.ambulanceopti.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Mission {
    private UUID id;
    private String missionCode;
    private UUID patientId;
    private UUID ambulanceId;
    private Long originHospitalId;
    private Long destinationHospitalId;
    private String pickupAddress;
    private BigDecimal pickupLatitude;
    private BigDecimal pickupLongitude;
    private OffsetDateTime scheduledAt;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
    private MissionStatus status;
    private Integer priorityLevel;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    
    // Transient fields for active tracking
    private BigDecimal currentLatitude;
    private BigDecimal currentLongitude;

    public Mission() {
    }

    public Mission(
            UUID id,
            String missionCode,
            UUID patientId,
            UUID ambulanceId,
            Long originHospitalId,
            Long destinationHospitalId,
            String pickupAddress,
            BigDecimal pickupLatitude,
            BigDecimal pickupLongitude,
            OffsetDateTime scheduledAt,
            OffsetDateTime startedAt,
            OffsetDateTime completedAt,
            MissionStatus status,
            Integer priorityLevel,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.missionCode = missionCode;
        this.patientId = patientId;
        this.ambulanceId = ambulanceId;
        this.originHospitalId = originHospitalId;
        this.destinationHospitalId = destinationHospitalId;
        this.pickupAddress = pickupAddress;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.scheduledAt = scheduledAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.status = status;
        this.priorityLevel = priorityLevel;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMissionCode() {
        return missionCode;
    }

    public void setMissionCode(String missionCode) {
        this.missionCode = missionCode;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public UUID getAmbulanceId() {
        return ambulanceId;
    }

    public void setAmbulanceId(UUID ambulanceId) {
        this.ambulanceId = ambulanceId;
    }

    public Long getOriginHospitalId() {
        return originHospitalId;
    }

    public void setOriginHospitalId(Long originHospitalId) {
        this.originHospitalId = originHospitalId;
    }

    public Long getDestinationHospitalId() {
        return destinationHospitalId;
    }

    public void setDestinationHospitalId(Long destinationHospitalId) {
        this.destinationHospitalId = destinationHospitalId;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public BigDecimal getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(BigDecimal pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public BigDecimal getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(BigDecimal pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public OffsetDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(OffsetDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(OffsetDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(OffsetDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public void setStatus(MissionStatus status) {
        this.status = status;
    }

    public Integer getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(Integer priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public BigDecimal getCurrentLatitude() {
        return currentLatitude;
    }

    public void setCurrentLatitude(BigDecimal currentLatitude) {
        this.currentLatitude = currentLatitude;
    }

    public BigDecimal getCurrentLongitude() {
        return currentLongitude;
    }

    public void setCurrentLongitude(BigDecimal currentLongitude) {
        this.currentLongitude = currentLongitude;
    }

    @Override
    public String toString() {
        return "Mission{" +
                "id=" + id +
                ", missionCode='" + missionCode + '\'' +
                ", patientId=" + patientId +
                ", ambulanceId=" + ambulanceId +
                ", originHospitalId=" + originHospitalId +
                ", destinationHospitalId=" + destinationHospitalId +
                ", pickupAddress='" + pickupAddress + '\'' +
                ", pickupLatitude=" + pickupLatitude +
                ", pickupLongitude=" + pickupLongitude +
                ", scheduledAt=" + scheduledAt +
                ", startedAt=" + startedAt +
                ", completedAt=" + completedAt +
                ", status=" + status +
                ", priorityLevel=" + priorityLevel +
                ", notes='" + notes + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
