package com.souss.ambulanceopti.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Ambulance {
    private UUID id;
    private String registrationNumber;
    private String model;
    private Integer capacity;
    private AmbulanceStatus status;
    private Long currentHospitalId;
    private Boolean isActive;
    private BigDecimal currentLatitude;
    private BigDecimal currentLongitude;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Ambulance() {
    }

    public Ambulance(
            UUID id,
            String registrationNumber,
            String model,
            Integer capacity,
            AmbulanceStatus status,
            Long currentHospitalId,
            Boolean isActive,
            BigDecimal currentLatitude,
            BigDecimal currentLongitude,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.capacity = capacity;
        this.status = status;
        this.currentHospitalId = currentHospitalId;
        this.isActive = isActive;
        this.currentLatitude = currentLatitude;
        this.currentLongitude = currentLongitude;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public AmbulanceStatus getStatus() {
        return status;
    }

    public void setStatus(AmbulanceStatus status) {
        this.status = status;
    }

    public Long getCurrentHospitalId() {
        return currentHospitalId;
    }

    public void setCurrentHospitalId(Long currentHospitalId) {
        this.currentHospitalId = currentHospitalId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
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

    @Override
    public String toString() {
        return "Ambulance{" +
                "id=" + id +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", model='" + model + '\'' +
                ", capacity=" + capacity +
                ", status=" + status +
                ", currentHospitalId=" + currentHospitalId +
                ", isActive=" + isActive +
                ", currentLatitude=" + currentLatitude +
                ", currentLongitude=" + currentLongitude +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
