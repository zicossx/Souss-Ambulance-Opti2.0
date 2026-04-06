package com.souss.ambulanceopti.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.souss.ambulanceopti.model.Patient;
import com.souss.ambulanceopti.repository.PatientRepository;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;
import java.util.UUID;

public class PatientProfileHandler extends BaseHandler {

    private final PatientRepository patientRepo = new PatientRepository();

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"PUT".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\": \"Method Not Allowed\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        // Expected: /api/patients/{id}/profile
        String[] segments = path.split("/");
        if (segments.length < 5 || !"profile".equals(segments[4])) {
            writeJson(exchange, 400, "{\"error\": \"Bad Request: Invalid URL\"}");
            return;
        }

        String idStr = segments[3];
        UUID patientId;
        try {
            patientId = UUID.fromString(idStr);
        } catch (IllegalArgumentException e) {
            writeJson(exchange, 400, "{\"error\": \"Invalid Patient ID format\"}");
            return;
        }

        String bodyText = readBody(exchange);
        if (bodyText == null || bodyText.isBlank()) {
            writeJson(exchange, 400, "{\"error\": \"Bad Request: Empty Body\"}");
            return;
        }

        Map<String, Object> body;
        try {
            body = JsonUtil.MAPPER.readValue(bodyText, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            writeJson(exchange, 400, "{\"error\": \"Bad Request: Invalid JSON\"}");
            return;
        }

        try {
            Patient p = patientRepo.findById(patientId);
            if (p == null) {
                writeJson(exchange, 404, "{\"error\": \"Patient not found\"}");
                return;
            }

            if (body.containsKey("age")) {
                Object ageObj = body.get("age");
                if (ageObj instanceof Integer) {
                    p.setAge((Integer) ageObj);
                } else if (ageObj instanceof String) {
                    p.setAge(Integer.parseInt((String) ageObj));
                }
            }
            if (body.containsKey("bloodType")) {
                p.setBloodType((String) body.get("bloodType"));
            }

            patientRepo.update(p);
            writeJson(exchange, 200, "{\"status\": \"success\"}");
        } catch (Exception e) {
            e.printStackTrace();
            writeJson(exchange, 500, "{\"error\": \"Internal Server Error\"}");
        }
    }
}
