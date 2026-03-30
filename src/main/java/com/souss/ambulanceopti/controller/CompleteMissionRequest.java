package com.souss.ambulanceopti.controller;

import java.util.UUID;

public class CompleteMissionRequest {
    private UUID missionId;

    public CompleteMissionRequest() {
    }

    public CompleteMissionRequest(UUID missionId) {
        this.missionId = missionId;
    }

    public UUID getMissionId() {
        return missionId;
    }

    public void setMissionId(UUID missionId) {
        this.missionId = missionId;
    }
}
