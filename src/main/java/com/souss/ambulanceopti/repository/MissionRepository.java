package com.souss.ambulanceopti.repository;

import com.souss.ambulanceopti.model.Mission;
import com.souss.ambulanceopti.model.MissionStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MissionRepository implements CrudRepository<Mission, UUID> {

    @Override
    public Mission findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, mission_code, patient_id, ambulance_id,
                       origin_hospital_id, destination_hospital_id,
                       pickup_address, pickup_latitude, pickup_longitude,
                       scheduled_at, started_at, completed_at,
                       status, priority_level, notes,
                       created_at, updated_at
                FROM mission
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Mission> findAll() throws SQLException {
        String sql = """
                SELECT id, mission_code, patient_id, ambulance_id,
                       origin_hospital_id, destination_hospital_id,
                       pickup_address, pickup_latitude, pickup_longitude,
                       scheduled_at, started_at, completed_at,
                       status, priority_level, notes,
                       created_at, updated_at
                FROM mission
                ORDER BY scheduled_at NULLS LAST, created_at DESC
                """;

        List<Mission> result = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    @Override
    public Mission insert(Mission entity) throws SQLException {
        String sql = """
                INSERT INTO mission (
                    mission_code, patient_id, ambulance_id,
                    origin_hospital_id, destination_hospital_id,
                    pickup_address, pickup_latitude, pickup_longitude,
                    scheduled_at, started_at, completed_at,
                    status, priority_level, notes
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getMissionCode());
            ps.setObject(2, entity.getPatientId());
            ps.setObject(3, entity.getAmbulanceId());

            if (entity.getOriginHospitalId() == null) {
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(4, entity.getOriginHospitalId());
            }
            if (entity.getDestinationHospitalId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, entity.getDestinationHospitalId());
            }

            if (entity.getPickupAddress() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, entity.getPickupAddress());
            }

            BigDecimal lat = entity.getPickupLatitude();
            if (lat == null) {
                ps.setNull(7, Types.NUMERIC);
            } else {
                ps.setBigDecimal(7, lat);
            }

            BigDecimal lon = entity.getPickupLongitude();
            if (lon == null) {
                ps.setNull(8, Types.NUMERIC);
            } else {
                ps.setBigDecimal(8, lon);
            }

            OffsetDateTime scheduledAt = entity.getScheduledAt();
            if (scheduledAt == null) {
                ps.setNull(9, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(9, scheduledAt);
            }

            OffsetDateTime startedAt = entity.getStartedAt();
            if (startedAt == null) {
                ps.setNull(10, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(10, startedAt);
            }

            OffsetDateTime completedAt = entity.getCompletedAt();
            if (completedAt == null) {
                ps.setNull(11, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(11, completedAt);
            }

            MissionStatus status = entity.getStatus() != null ? entity.getStatus() : MissionStatus.PENDING;
            ps.setObject(12, status.toDbValue(), Types.OTHER);

            ps.setInt(13, entity.getPriorityLevel() != null ? entity.getPriorityLevel() : 2);

            if (entity.getNotes() == null) {
                ps.setNull(14, Types.VARCHAR);
            } else {
                ps.setString(14, entity.getNotes());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    entity.setId((UUID) rs.getObject("id"));
                }
            }
        }
        return entity;
    }

    @Override
    public void update(Mission entity) throws SQLException {
        String sql = """
                UPDATE mission
                SET mission_code = ?,
                    patient_id = ?,
                    ambulance_id = ?,
                    origin_hospital_id = ?,
                    destination_hospital_id = ?,
                    pickup_address = ?,
                    pickup_latitude = ?,
                    pickup_longitude = ?,
                    scheduled_at = ?,
                    started_at = ?,
                    completed_at = ?,
                    status = ?,
                    priority_level = ?,
                    notes = ?
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getMissionCode());
            ps.setObject(2, entity.getPatientId());
            ps.setObject(3, entity.getAmbulanceId());

            if (entity.getOriginHospitalId() == null) {
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(4, entity.getOriginHospitalId());
            }
            if (entity.getDestinationHospitalId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, entity.getDestinationHospitalId());
            }

            if (entity.getPickupAddress() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, entity.getPickupAddress());
            }

            if (entity.getPickupLatitude() == null) {
                ps.setNull(7, Types.NUMERIC);
            } else {
                ps.setBigDecimal(7, entity.getPickupLatitude());
            }

            if (entity.getPickupLongitude() == null) {
                ps.setNull(8, Types.NUMERIC);
            } else {
                ps.setBigDecimal(8, entity.getPickupLongitude());
            }

            if (entity.getScheduledAt() == null) {
                ps.setNull(9, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(9, entity.getScheduledAt());
            }

            if (entity.getStartedAt() == null) {
                ps.setNull(10, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(10, entity.getStartedAt());
            }

            if (entity.getCompletedAt() == null) {
                ps.setNull(11, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setObject(11, entity.getCompletedAt());
            }

            MissionStatus status = entity.getStatus() != null ? entity.getStatus() : MissionStatus.PENDING;
            ps.setObject(12, status.toDbValue(), Types.OTHER);

            ps.setInt(13, entity.getPriorityLevel() != null ? entity.getPriorityLevel() : 2);

            if (entity.getNotes() == null) {
                ps.setNull(14, Types.VARCHAR);
            } else {
                ps.setString(14, entity.getNotes());
            }

            ps.setObject(15, entity.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM mission WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        }
    }

    public Mission findActiveMission() throws SQLException {
        String sql = """
                SELECT id, mission_code, patient_id, ambulance_id,
                       origin_hospital_id, destination_hospital_id,
                       pickup_address, pickup_latitude, pickup_longitude,
                       scheduled_at, started_at, completed_at,
                       status, priority_level, notes,
                       created_at, updated_at
                FROM mission
                WHERE status IN ('dispatched', 'in_progress')
                ORDER BY updated_at DESC
                LIMIT 1
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }
    }

    public List<Mission> findAllActiveMissions() throws SQLException {
        String sql = """
                SELECT id, mission_code, patient_id, ambulance_id,
                       origin_hospital_id, destination_hospital_id,
                       pickup_address, pickup_latitude, pickup_longitude,
                       scheduled_at, started_at, completed_at,
                       status, priority_level, notes,
                       created_at, updated_at
                FROM mission
                WHERE status IN ('pending', 'dispatched', 'in_progress')
                ORDER BY updated_at DESC
                """;
        List<Mission> result = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    private Mission mapRow(ResultSet rs) throws SQLException {
        Mission m = new Mission();
        m.setId((UUID) rs.getObject("id"));
        m.setMissionCode(rs.getString("mission_code"));
        m.setPatientId((UUID) rs.getObject("patient_id"));
        m.setAmbulanceId((UUID) rs.getObject("ambulance_id"));

        long originId = rs.getLong("origin_hospital_id");
        if (rs.wasNull()) {
            m.setOriginHospitalId(null);
        } else {
            m.setOriginHospitalId(originId);
        }

        long destinationId = rs.getLong("destination_hospital_id");
        if (rs.wasNull()) {
            m.setDestinationHospitalId(null);
        } else {
            m.setDestinationHospitalId(destinationId);
        }

        m.setPickupAddress(rs.getString("pickup_address"));
        m.setPickupLatitude(rs.getBigDecimal("pickup_latitude"));
        m.setPickupLongitude(rs.getBigDecimal("pickup_longitude"));

        m.setScheduledAt(rs.getObject("scheduled_at", OffsetDateTime.class));
        m.setStartedAt(rs.getObject("started_at", OffsetDateTime.class));
        m.setCompletedAt(rs.getObject("completed_at", OffsetDateTime.class));

        m.setStatus(MissionStatus.fromDbValue(rs.getString("status")));

        int priority = rs.getInt("priority_level");
        if (rs.wasNull()) {
            m.setPriorityLevel(null);
        } else {
            m.setPriorityLevel(priority);
        }

        m.setNotes(rs.getString("notes"));
        m.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        m.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return m;
    }
}
