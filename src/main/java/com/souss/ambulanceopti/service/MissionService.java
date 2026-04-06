package com.souss.ambulanceopti.service;

import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.model.AmbulanceStatus;
import com.souss.ambulanceopti.model.Mission;
import com.souss.ambulanceopti.model.MissionStatus;
import com.souss.ambulanceopti.repository.AmbulanceRepository;
import com.souss.ambulanceopti.repository.DbConnection;
import com.souss.ambulanceopti.repository.HospitalRepository;
import com.souss.ambulanceopti.repository.MissionRepository;
import com.souss.ambulanceopti.exception.AppException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class MissionService {

    private final MissionRepository missionRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final OptimizationService optimizationService;

    public MissionService() {
        this(
                new MissionRepository(),
                new AmbulanceRepository(),
                new OptimizationService(new AmbulanceRepository(), new HospitalRepository())
        );
    }

    public MissionService(MissionRepository missionRepository, AmbulanceRepository ambulanceRepository) {
        this(
                missionRepository,
                ambulanceRepository,
                new OptimizationService(ambulanceRepository, new HospitalRepository())
        );
    }

    public MissionService(
            MissionRepository missionRepository,
            AmbulanceRepository ambulanceRepository,
            OptimizationService optimizationService
    ) {
        this.missionRepository = missionRepository;
        this.ambulanceRepository = ambulanceRepository;
        this.optimizationService = optimizationService;
    }

    public Mission findById(UUID id) throws SQLException {
        return missionRepository.findById(id);
    }

    public List<Mission> findAll() throws SQLException {
        return missionRepository.findAll();
    }

    public Mission create(Mission mission) throws SQLException {
        return missionRepository.insert(mission);
    }

    public void update(Mission mission) throws SQLException {
        missionRepository.update(mission);
    }

    public void delete(UUID id) throws SQLException {
        missionRepository.delete(id);
    }

    public void dispatchMission(UUID missionId, UUID ambulanceId) throws SQLException {
        Mission mission = missionRepository.findById(missionId);
        if (mission == null) {
            throw new IllegalArgumentException("Mission introuvable pour l'id: " + missionId);
        }

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId);
        if (ambulance == null) {
            throw new IllegalArgumentException("Ambulance introuvable pour l'id: " + ambulanceId);
        }

        AmbulanceStatus ambulanceStatus = ambulance.getStatus();
        if (!AmbulanceStatus.AVAILABLE.equals(ambulanceStatus)) {
            if (AmbulanceStatus.MAINTENANCE.equals(ambulanceStatus)) {
                throw new IllegalStateException("Impossible d'assigner la mission: ambulance en maintenance.");
            }
            throw new IllegalStateException("Impossible d'assigner la mission: ambulance non disponible (" + ambulanceStatus + ").");
        }

        Connection connection = null;
        try {
            connection = DbConnection.getConnection();
            connection.setAutoCommit(false);

            String updateMissionSql = "UPDATE mission SET ambulance_id = ?, status = ? WHERE id = ?";
            try (PreparedStatement psMission = connection.prepareStatement(updateMissionSql)) {
                psMission.setObject(1, ambulanceId);
                psMission.setObject(2, MissionStatus.DISPATCHED.toDbValue(), Types.OTHER);
                psMission.setObject(3, missionId);
                psMission.executeUpdate();
            }

            String updateAmbulanceSql = "UPDATE ambulance SET status = ? WHERE id = ?";
            try (PreparedStatement psAmbulance = connection.prepareStatement(updateAmbulanceSql)) {
                psAmbulance.setObject(1, AmbulanceStatus.ON_MISSION.toDbValue(), Types.OTHER);
                psAmbulance.setObject(2, ambulanceId);
                psAmbulance.executeUpdate();
            }

            connection.commit();
        } catch (SQLException | AppException e) {
            if (connection != null) {
                connection.rollback();
            }
            throw e;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
                connection.close();
            }
        }
    }

    public void completeMission(UUID missionId) throws SQLException {
        Mission mission = missionRepository.findById(missionId);
        if (mission == null) {
            throw new IllegalArgumentException("Mission introuvable pour l'id: " + missionId);
        }

        UUID ambulanceId = mission.getAmbulanceId();
        if (ambulanceId == null) {
            throw new IllegalStateException("Impossible de finaliser la mission: aucune ambulance n'est associee.");
        }

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId);
        if (ambulance == null) {
            throw new IllegalStateException("Impossible de finaliser la mission: ambulance associee introuvable.");
        }

        mission.setStatus(MissionStatus.COMPLETED);
        mission.setCompletedAt(OffsetDateTime.now());
        missionRepository.update(mission);

        ambulance.setStatus(AmbulanceStatus.AVAILABLE);
        ambulanceRepository.update(ambulance);
    }

    public void autoDispatchMission(UUID missionId) throws SQLException {
        Mission mission = missionRepository.findById(missionId);
        if (mission == null) {
            throw new IllegalArgumentException("Mission introuvable pour l'id: " + missionId);
        }
        if (mission.getPickupLatitude() == null || mission.getPickupLongitude() == null) {
            throw new IllegalStateException("Impossible d'auto-assigner: coordonnees de mission manquantes.");
        }

        Ambulance bestAmbulance = optimizationService.findBestAmbulanceForMission(
                mission.getPickupLatitude(),
                mission.getPickupLongitude()
        );

        dispatchMission(missionId, bestAmbulance.getId());
    }

    public String createEmergencyMission(com.souss.ambulanceopti.controller.EmergencyRequest request) throws SQLException {
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new IllegalArgumentException("Coordonnees GPS (latitude, longitude) requises.");
        }

        Mission mission = new Mission();
        mission.setStatus(MissionStatus.PENDING);
        if (request.getPatientId() != null) {
            mission.setPatientId(request.getPatientId());
        }
        mission.setPickupLatitude(request.getLatitude());
        mission.setPickupLongitude(request.getLongitude());
        mission.setPriorityLevel(1);
        mission.setMissionCode("URG-" + System.currentTimeMillis());
        mission.setNotes("Mission d'urgence creee via SOS patient");

        Mission saved = missionRepository.insert(mission);
        return saved.getId().toString();
    }

    public Mission getCurrentActiveMission() throws SQLException {
        return missionRepository.findActiveMission();
    }

    public List<Mission> findAllActiveMissions() throws SQLException {
        return missionRepository.findAllActiveMissions();
    }
}
