package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.model.Mission;
import com.souss.ambulanceopti.model.Patient;
import com.souss.ambulanceopti.service.MissionService;
import com.souss.ambulanceopti.repository.PatientRepository;
import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.repository.AmbulanceRepository;
import com.sun.net.httpserver.HttpExchange;

public class MissionActiveHandler extends BaseHandler {

    private final MissionService missionService;
    private final PatientRepository patientRepository;
    private final AmbulanceRepository ambulanceRepository;

    public MissionActiveHandler(MissionService missionService) {
        this.missionService = missionService;
        this.patientRepository = new PatientRepository();
        this.ambulanceRepository = new AmbulanceRepository();
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        Mission activeMission = missionService.getCurrentActiveMission();

        if (activeMission == null) {
            writeJson(exchange, 404, "{\"error\":\"Aucune mission active trouvée.\"}");
            return;
        }

        ActiveMissionResponse response = new ActiveMissionResponse();
        response.setId(activeMission.getId());
        response.setPickupLatitude(activeMission.getPickupLatitude());
        response.setPickupLongitude(activeMission.getPickupLongitude());

        if (activeMission.getAmbulanceId() != null) {
            Ambulance amb = ambulanceRepository.findById(activeMission.getAmbulanceId());
            if (amb != null) {
                response.setCurrentLatitude(amb.getCurrentLatitude());
                response.setCurrentLongitude(amb.getCurrentLongitude());
            }
        }

        if (activeMission.getPatientId() != null) {
            Patient p = patientRepository.findById(activeMission.getPatientId());
            if (p != null) {
                response.setPatientFirstName(p.getFirstName());
                response.setPatientLastName(p.getLastName());
                response.setPatientPhone(p.getPhone());
            }
        }

        String json = JsonUtil.MAPPER.writeValueAsString(response);
        writeJson(exchange, 200, json);
    }
}
