package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.service.AmbulanceService;
import com.sun.net.httpserver.HttpExchange;

import java.util.List;

public class AmbulanceAvailableHandler extends BaseHandler {

    private final AmbulanceService ambulanceService;

    public AmbulanceAvailableHandler(AmbulanceService ambulanceService) {
        this.ambulanceService = ambulanceService;
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        List<Ambulance> available = ambulanceService.getAvailableAmbulances();
        String json = JsonUtil.MAPPER.writeValueAsString(available);
        writeJson(exchange, 200, json);
    }
}
