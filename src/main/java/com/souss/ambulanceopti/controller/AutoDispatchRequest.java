package com.souss.ambulanceopti.controller;

import java.util.UUID;

public class AutoDispatchRequest {
    private UUID missionId;

    public AutoDispatchRequest() {
    }

    public AutoDispatchRequest(UUID missionId) {
        this.missionId = missionId;
    }

    public UUID getMissionId() {
        return missionId;
    }

    public void setMissionId(UUID missionId) {
        this.missionId = missionId;
    }
}
