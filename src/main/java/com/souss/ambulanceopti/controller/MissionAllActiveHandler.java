package com.souss.ambulanceopti.controller;

import com.souss.ambulanceopti.model.Mission;
import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.repository.AmbulanceRepository;
import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpExchange;

import java.util.List;

public class MissionAllActiveHandler extends BaseHandler {

    private final MissionService missionService;
    private final AmbulanceRepository ambulanceRepository;

    public MissionAllActiveHandler(MissionService missionService) {
        this.missionService = missionService;
        this.ambulanceRepository = new AmbulanceRepository();
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws Exception {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            writeJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        List<Mission> missions = missionService.findAllActiveMissions();
        for (Mission activeMission : missions) {
            if (activeMission.getAmbulanceId() != null) {
                Ambulance amb = ambulanceRepository.findById(activeMission.getAmbulanceId());
                if (amb != null) {
                    activeMission.setCurrentLatitude(amb.getCurrentLatitude());
                    activeMission.setCurrentLongitude(amb.getCurrentLongitude());
                }
            }
        }
        String json = JsonUtil.MAPPER.writeValueAsString(missions);
        writeJson(exchange, 200, json);
    }
}
