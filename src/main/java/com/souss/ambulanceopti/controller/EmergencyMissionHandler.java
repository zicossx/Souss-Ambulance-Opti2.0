package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

public class EmergencyMissionHandler extends BaseHandler {

    private final MissionService missionService;

    public EmergencyMissionHandler(MissionService missionService) {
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
            throw new IllegalArgumentException("Body JSON requis: {\"latitude\":...,\"longitude\":...}");
        }

        EmergencyRequest req = JsonUtil.MAPPER.readValue(body, EmergencyRequest.class);
        if (req.getLatitude() == null || req.getLongitude() == null) {
            throw new IllegalArgumentException("latitude et longitude sont requis.");
        }

        String missionId = missionService.createEmergencyMission(req);
        String response = "{\"missionId\":\"" + missionId + "\"}";
        writeJson(exchange, 201, response);
    }
}
