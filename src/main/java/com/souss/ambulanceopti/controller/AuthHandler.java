package com.souss.ambulanceopti.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.souss.ambulanceopti.model.Driver;
import com.souss.ambulanceopti.model.Hospital;
import com.souss.ambulanceopti.model.Patient;
import com.souss.ambulanceopti.repository.DriverRepository;
import com.souss.ambulanceopti.repository.HospitalRepository;
import com.souss.ambulanceopti.repository.PatientRepository;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;

public class AuthHandler extends BaseHandler {

    private final PatientRepository patientRepo = new PatientRepository();
    private final DriverRepository driverRepo = new DriverRepository();
    private final HospitalRepository hospitalRepo = new HospitalRepository();

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\": \"Method Not Allowed\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();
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
            if (path.endsWith("/patient/register")) {
                handlePatientRegister(exchange, body);
            } else if (path.endsWith("/patient/login")) {
                handlePatientLogin(exchange, body);
            } else if (path.endsWith("/driver/register")) {
                handleDriverRegister(exchange, body);
            } else if (path.endsWith("/driver/login")) {
                handleDriverLogin(exchange, body);
            } else if (path.endsWith("/hospital/register")) {
                handleHospitalRegister(exchange, body);
            } else if (path.endsWith("/hospital/login")) {
                handleHospitalLogin(exchange, body);
            } else {
                writeJson(exchange, 404, "{\"error\": \"Not Found\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            writeJson(exchange, 500, "{\"error\": \"Internal Server Error\"}");
        }
    }

    private void handlePatientRegister(HttpExchange exchange, Map<String, Object> body) throws Exception {
        Patient p = new Patient();
        String name = (String) body.get("name");
        if (name != null) {
            String[] parts = name.split(" ", 2);
            p.setFirstName(parts[0]);
            if (parts.length > 1) p.setLastName(parts[1]);
        }
        p.setPhone((String) body.get("phone"));
        p.setPassword((String) body.get("password"));
        
        p = patientRepo.insert(p);
        writeJson(exchange, 201, "{\"status\": \"success\", \"id\": \"" + p.getId() + "\"}");
    }

    private void handlePatientLogin(HttpExchange exchange, Map<String, Object> body) throws Exception {
        String phone = (String) body.get("phone");
        String password = (String) body.get("password");
        Patient p = patientRepo.findByPhoneAndPassword(phone, password);
        if (p != null) {
            writeJson(exchange, 200, "{\"status\": \"success\", \"id\": \"" + p.getId() + "\"}");
        } else {
            writeJson(exchange, 401, "{\"error\": \"Invalid credentials\"}");
        }
    }

    private void handleDriverRegister(HttpExchange exchange, Map<String, Object> body) throws Exception {
        Driver d = new Driver();
        String name = (String) body.get("name");
        if (name != null) {
            String[] parts = name.split(" ", 2);
            d.setFirstName(parts[0]);
            if (parts.length > 1) d.setLastName(parts[1]);
        }
        d.setLicenseNumber((String) body.get("licenseNumber"));
        d.setPhone((String) body.get("phone"));
        d.setPassword((String) body.get("password"));
        
        d = driverRepo.insert(d);
        writeJson(exchange, 201, "{\"status\": \"success\", \"id\": \"" + d.getId() + "\"}");
    }

    private void handleDriverLogin(HttpExchange exchange, Map<String, Object> body) throws Exception {
        String licenseNumber = (String) body.get("licenseNumber");
        String password = (String) body.get("password");
        Driver d = driverRepo.findByLicenseNumberAndPassword(licenseNumber, password);
        if (d != null) {
            writeJson(exchange, 200, "{\"status\": \"success\", \"id\": \"" + d.getId() + "\"}");
        } else {
            writeJson(exchange, 401, "{\"error\": \"Invalid credentials\"}");
        }
    }

    private void handleHospitalRegister(HttpExchange exchange, Map<String, Object> body) throws Exception {
        Hospital h = new Hospital();
        h.setName((String) body.get("name"));
        h.setCode((String) body.get("code")); 
        h.setPassword((String) body.get("password"));
        
        h = hospitalRepo.insert(h);
        writeJson(exchange, 201, "{\"status\": \"success\", \"id\": " + h.getId() + "}");
    }

    private void handleHospitalLogin(HttpExchange exchange, Map<String, Object> body) throws Exception {
        String code = (String) body.get("code");
        String password = (String) body.get("password");
        Hospital h = hospitalRepo.findByCodeAndPassword(code, password);
        if (h != null) {
            writeJson(exchange, 200, "{\"status\": \"success\", \"id\": " + h.getId() + "}");
        } else {
            writeJson(exchange, 401, "{\"error\": \"Invalid credentials\"}");
        }
    }
}
