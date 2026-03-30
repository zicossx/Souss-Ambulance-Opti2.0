package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.service.AmbulanceService;
import com.sun.net.httpserver.HttpExchange;

import java.util.List;

public class AmbulanceAllHandler extends BaseHandler {

    private final AmbulanceService ambulanceService;

    public AmbulanceAllHandler(AmbulanceService ambulanceService) {
        this.ambulanceService = ambulanceService;
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        List<Ambulance> all = ambulanceService.getAllAmbulances();
        String json = JsonUtil.MAPPER.writeValueAsString(all);
        writeJson(exchange, 200, json);
    }
}
