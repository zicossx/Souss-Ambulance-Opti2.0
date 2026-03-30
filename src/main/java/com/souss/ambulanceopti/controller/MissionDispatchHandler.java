package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

public class MissionDispatchHandler extends BaseHandler {

    private final MissionService missionService;

    public MissionDispatchHandler(MissionService missionService) {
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
            throw new IllegalArgumentException("Body JSON requis: {\"missionId\":\"...\",\"ambulanceId\":\"...\"}");
        }

        DispatchMissionRequest req = JsonUtil.MAPPER.readValue(body, DispatchMissionRequest.class);
        if (req.getMissionId() == null || req.getAmbulanceId() == null) {
            throw new IllegalArgumentException("missionId et ambulanceId sont requis.");
        }

        missionService.dispatchMission(req.getMissionId(), req.getAmbulanceId());
        writeJson(exchange, 200, "{\"status\":\"ok\"}");
    }
}
