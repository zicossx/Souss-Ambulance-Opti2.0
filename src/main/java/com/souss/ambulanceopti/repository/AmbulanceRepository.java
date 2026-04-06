package com.souss.ambulanceopti.repository;

import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.model.AmbulanceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AmbulanceRepository implements CrudRepository<Ambulance, UUID> {

    @Override
    public Ambulance findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, registration_number, model, capacity, status, current_hospital_id, is_active, current_latitude, current_longitude, created_at, updated_at
                FROM ambulance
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
    public List<Ambulance> findAll() throws SQLException {
        String sql = """
                SELECT id, registration_number, model, capacity, status, current_hospital_id, is_active, current_latitude, current_longitude, created_at, updated_at
                FROM ambulance
                ORDER BY registration_number
                """;

        List<Ambulance> result = new ArrayList<>();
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
    public Ambulance insert(Ambulance entity) throws SQLException {
        String sql = """
                INSERT INTO ambulance (registration_number, model, capacity, status, current_hospital_id, is_active, current_latitude, current_longitude)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getRegistrationNumber());
            if (entity.getModel() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, entity.getModel());
            }
            ps.setInt(3, entity.getCapacity() != null ? entity.getCapacity() : 1);

            AmbulanceStatus status = entity.getStatus() != null ? entity.getStatus() : AmbulanceStatus.AVAILABLE;
            ps.setObject(4, status.toDbValue(), Types.OTHER);

            if (entity.getCurrentHospitalId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, entity.getCurrentHospitalId());
            }
            ps.setBoolean(6, entity.getIsActive() != null ? entity.getIsActive() : true);
            ps.setObject(7, entity.getCurrentLatitude());
            ps.setObject(8, entity.getCurrentLongitude());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    entity.setId((UUID) rs.getObject("id"));
                }
            }
        }
        return entity;
    }

    @Override
    public void update(Ambulance entity) throws SQLException {
        String sql = """
                UPDATE ambulance
                SET registration_number = ?,
                    model = ?,
                    capacity = ?,
                    status = ?,
                    current_hospital_id = ?,
                    is_active = ?,
                    current_latitude = ?,
                    current_longitude = ?
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getRegistrationNumber());
            if (entity.getModel() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, entity.getModel());
            }
            ps.setInt(3, entity.getCapacity() != null ? entity.getCapacity() : 1);

            AmbulanceStatus status = entity.getStatus() != null ? entity.getStatus() : AmbulanceStatus.AVAILABLE;
            ps.setObject(4, status.toDbValue(), Types.OTHER);

            if (entity.getCurrentHospitalId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, entity.getCurrentHospitalId());
            }
            ps.setBoolean(6, entity.getIsActive() != null ? entity.getIsActive() : true);
            ps.setObject(7, entity.getCurrentLatitude());
            ps.setObject(8, entity.getCurrentLongitude());
            ps.setObject(9, entity.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM ambulance WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        }
    }

    private Ambulance mapRow(ResultSet rs) throws SQLException {
        Ambulance a = new Ambulance();
        a.setId((UUID) rs.getObject("id"));
        a.setRegistrationNumber(rs.getString("registration_number"));
        a.setModel(rs.getString("model"));
        int capacity = rs.getInt("capacity");
        if (rs.wasNull()) {
            a.setCapacity(null);
        } else {
            a.setCapacity(capacity);
        }

        String status = rs.getString("status");
        a.setStatus(AmbulanceStatus.fromDbValue(status));

        long hospId = rs.getLong("current_hospital_id");
        if (rs.wasNull()) {
            a.setCurrentHospitalId(null);
        } else {
            a.setCurrentHospitalId(hospId);
        }

        a.setIsActive(rs.getBoolean("is_active"));
        a.setCurrentLatitude(rs.getBigDecimal("current_latitude"));
        a.setCurrentLongitude(rs.getBigDecimal("current_longitude"));
        a.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        a.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return a;
    }
}
