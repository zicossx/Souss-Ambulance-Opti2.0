package com.souss.ambulanceopti.repository;

import com.souss.ambulanceopti.model.Driver;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DriverRepository implements CrudRepository<Driver, UUID> {

    @Override
    public Driver findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, phone, license_number, hire_date, ambulance_id, is_active, password, created_at, updated_at
                FROM driver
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
    public List<Driver> findAll() throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, phone, license_number, hire_date, ambulance_id, is_active, password, created_at, updated_at
                FROM driver
                ORDER BY last_name, first_name
                """;

        List<Driver> result = new ArrayList<>();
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
    public Driver insert(Driver entity) throws SQLException {
        String sql = """
                INSERT INTO driver (first_name, last_name, phone, license_number, hire_date, ambulance_id, is_active, password)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getPhone());
            ps.setString(4, entity.getLicenseNumber());

            LocalDate hireDate = entity.getHireDate();
            if (hireDate == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setObject(5, hireDate);
            }

            UUID ambulanceId = entity.getAmbulanceId();
            if (ambulanceId == null) {
                ps.setNull(6, Types.OTHER);
            } else {
                ps.setObject(6, ambulanceId);
            }

            ps.setBoolean(7, entity.getIsActive() != null ? entity.getIsActive() : true);

            if (entity.getPassword() == null) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, entity.getPassword());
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
    public void update(Driver entity) throws SQLException {
        String sql = """
                UPDATE driver
                SET first_name = ?,
                    last_name = ?,
                    phone = ?,
                    license_number = ?,
                    hire_date = ?,
                    ambulance_id = ?,
                    is_active = ?,
                    password = ?
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getPhone());
            ps.setString(4, entity.getLicenseNumber());

            if (entity.getHireDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setObject(5, entity.getHireDate());
            }

            if (entity.getAmbulanceId() == null) {
                ps.setNull(6, Types.OTHER);
            } else {
                ps.setObject(6, entity.getAmbulanceId());
            }

            ps.setBoolean(7, entity.getIsActive() != null ? entity.getIsActive() : true);
            if (entity.getPassword() == null) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, entity.getPassword());
            }
            ps.setObject(9, entity.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM driver WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        }
    }

    private Driver mapRow(ResultSet rs) throws SQLException {
        Driver d = new Driver();
        d.setId((UUID) rs.getObject("id"));
        d.setFirstName(rs.getString("first_name"));
        d.setLastName(rs.getString("last_name"));
        d.setPhone(rs.getString("phone"));
        d.setLicenseNumber(rs.getString("license_number"));
        d.setHireDate(rs.getObject("hire_date", LocalDate.class));
        d.setAmbulanceId((UUID) rs.getObject("ambulance_id"));
        d.setIsActive(rs.getBoolean("is_active"));
        d.setPassword(rs.getString("password"));
        d.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        d.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return d;
    }

    public Driver findByLicenseNumberAndPassword(String licenseNumber, String password) throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, phone, license_number, hire_date, ambulance_id, is_active, password, created_at, updated_at
                FROM driver
                WHERE license_number = ? AND password = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, licenseNumber);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }
}
