package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.model.Mission;
import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

import java.util.UUID;

public class AutoDispatchHandler extends BaseHandler {

    private final MissionService missionService;

    public AutoDispatchHandler(MissionService missionService) {
        this.missionService = missionService;
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Body JSON requis: {\"missionId\":\"...\"}");
        }

        AutoDispatchRequest req = JsonUtil.MAPPER.readValue(body, AutoDispatchRequest.class);
        if (req.getMissionId() == null) {
            throw new IllegalArgumentException("missionId est requis.");
        }

        missionService.autoDispatchMission(req.getMissionId());

        Mission updatedMission = missionService.findById(req.getMissionId());
        if (updatedMission == null || updatedMission.getAmbulanceId() == null) {
            throw new IllegalStateException("Auto-dispatch effectue mais aucune ambulance assignee.");
        }

        UUID ambulanceId = updatedMission.getAmbulanceId();
        String response = "{\"message\":\"Mission auto-assignee avec succes\",\"ambulanceId\":\"" + ambulanceId + "\"}";
        writeJson(exchange, 200, response);
    }
}
