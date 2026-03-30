package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

public class MissionCompleteHandler extends BaseHandler {

    private final MissionService missionService;

    public MissionCompleteHandler(MissionService missionService) {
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

        CompleteMissionRequest req = JsonUtil.MAPPER.readValue(body, CompleteMissionRequest.class);
        if (req.getMissionId() == null) {
            throw new IllegalArgumentException("missionId est requis.");
        }

        missionService.completeMission(req.getMissionId());
        writeJson(exchange, 200, "{\"status\":\"ok\"}");
    }
}
