package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

import java.util.UUID;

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

        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");
        
        // Expecting /api/missions/{id}/complete
        // parts = ["", "api", "missions", "{id}", "complete"]
        if (parts.length >= 5 && "complete".equals(parts[4])) {
            String idStr = parts[3];
            try {
                UUID missionId = UUID.fromString(idStr);
                missionService.completeMission(missionId);
                writeJson(exchange, 200, "{\"status\":\"ok\"}");
                return;
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("missionId invalide : " + idStr);
            }
        }

        writeJson(exchange, 404, "{\"error\":\"Route not found\"}");
    }
}
