package com.souss.ambulanceopti.service;

import com.souss.ambulanceopti.exception.AppException;
import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.model.AmbulanceStatus;
import com.souss.ambulanceopti.model.Hospital;
import com.souss.ambulanceopti.repository.AmbulanceRepository;
import com.souss.ambulanceopti.repository.HospitalRepository;
import com.souss.ambulanceopti.util.DistanceUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OptimizationService {

    private final AmbulanceRepository ambulanceRepository;
    private final HospitalRepository hospitalRepository;

    public OptimizationService(AmbulanceRepository ambulanceRepository, HospitalRepository hospitalRepository) {
        this.ambulanceRepository = ambulanceRepository;
        this.hospitalRepository = hospitalRepository;
    }

    public Ambulance findBestAmbulanceForMission(BigDecimal missionLat, BigDecimal missionLon) throws SQLException {
        if (missionLat == null || missionLon == null) {
            throw new AppException("Coordonnees de mission manquantes.");
        }

        List<Ambulance> allAmbulances = ambulanceRepository.findAll();
        List<Ambulance> availableAmbulances = new ArrayList<>();
        for (Ambulance ambulance : allAmbulances) {
            if (AmbulanceStatus.AVAILABLE.equals(ambulance.getStatus())) {
                availableAmbulances.add(ambulance);
            }
        }

        if (availableAmbulances.isEmpty()) {
            throw new AppException("Aucune ambulance disponible");
        }

        Ambulance bestAmbulance = null;
        double minDistance = Double.MAX_VALUE;

        for (Ambulance ambulance : availableAmbulances) {
            Long hospitalId = ambulance.getCurrentHospitalId();
            if (hospitalId == null) {
                continue;
            }

            Hospital hospital = hospitalRepository.findById(hospitalId);
            if (hospital == null || hospital.getLatitude() == null || hospital.getLongitude() == null) {
                continue;
            }

            double distance = DistanceUtils.calculateHaversineDistance(
                    hospital.getLatitude().doubleValue(),
                    hospital.getLongitude().doubleValue(),
                    missionLat.doubleValue(),
                    missionLon.doubleValue()
            );

            if (distance < minDistance) {
                minDistance = distance;
                bestAmbulance = ambulance;
            }
        }

        if (bestAmbulance == null) {
            throw new AppException("Aucune ambulance disponible avec position valide.");
        }

        return bestAmbulance;
    }
}
