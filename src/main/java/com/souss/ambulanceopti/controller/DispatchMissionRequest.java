package com.souss.ambulanceopti.controller;

import java.util.UUID;

public class DispatchMissionRequest {
    private UUID missionId;
    private UUID ambulanceId;

    public DispatchMissionRequest() {
    }

    public DispatchMissionRequest(UUID missionId, UUID ambulanceId) {
        this.missionId = missionId;
        this.ambulanceId = ambulanceId;
    }

    public UUID getMissionId() {
        return missionId;
    }

    public void setMissionId(UUID missionId) {
        this.missionId = missionId;
    }

    public UUID getAmbulanceId() {
        return ambulanceId;
    }

    public void setAmbulanceId(UUID ambulanceId) {
        this.ambulanceId = ambulanceId;
    }
}
