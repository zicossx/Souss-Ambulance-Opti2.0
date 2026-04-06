package com.souss.ambulanceopti.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Driver {
    private UUID id;
    private String firstName;
    private String lastName;
    private String phone;
    private String licenseNumber;
    private LocalDate hireDate;
    private UUID ambulanceId;
    private Boolean isActive;
    private String password;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Driver() {
    }

    public Driver(
            UUID id,
            String firstName,
            String lastName,
            String phone,
            String licenseNumber,
            LocalDate hireDate,
            UUID ambulanceId,
            Boolean isActive,
            String password,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.hireDate = hireDate;
        this.ambulanceId = ambulanceId;
        this.isActive = isActive;
        this.password = password;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public UUID getAmbulanceId() {
        return ambulanceId;
    }

    public void setAmbulanceId(UUID ambulanceId) {
        this.ambulanceId = ambulanceId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
        return "Driver{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phone='" + phone + '\'' +
                ", licenseNumber='" + licenseNumber + '\'' +
                ", hireDate=" + hireDate +
                ", ambulanceId=" + ambulanceId +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
