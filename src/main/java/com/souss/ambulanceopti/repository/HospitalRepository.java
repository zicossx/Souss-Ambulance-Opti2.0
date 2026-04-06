package com.souss.ambulanceopti.repository;

import com.souss.ambulanceopti.model.Hospital;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class HospitalRepository implements CrudRepository<Hospital, Long> {

    @Override
    public Hospital findById(Long id) throws SQLException {
        String sql = """
                SELECT id, code, name, address_line, city, phone, latitude, longitude, is_active, password, created_at, updated_at
                FROM hospital
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Hospital> findAll() throws SQLException {
        String sql = """
                SELECT id, code, name, address_line, city, phone, latitude, longitude, is_active, password, created_at, updated_at
                FROM hospital
                ORDER BY id
                """;

        List<Hospital> result = new ArrayList<>();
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
    public Hospital insert(Hospital entity) throws SQLException {
        String sql = """
                INSERT INTO hospital (code, name, address_line, city, phone, latitude, longitude, is_active, password)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getCode());
            ps.setString(2, entity.getName());
            if (entity.getAddressLine() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, entity.getAddressLine());
            }
            ps.setString(4, entity.getCity());
            if (entity.getPhone() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, entity.getPhone());
            }
            if (entity.getLatitude() == null) {
                ps.setNull(6, Types.NUMERIC);
            } else {
                ps.setBigDecimal(6, entity.getLatitude());
            }
            if (entity.getLongitude() == null) {
                ps.setNull(7, Types.NUMERIC);
            } else {
                ps.setBigDecimal(7, entity.getLongitude());
            }
            ps.setBoolean(8, entity.getIsActive() != null ? entity.getIsActive() : true);

            if (entity.getPassword() == null) {
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(9, entity.getPassword());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getLong("id"));
                }
            }
        }
        return entity;
    }

    @Override
    public void update(Hospital entity) throws SQLException {
        String sql = """
                UPDATE hospital
                SET code = ?,
                    name = ?,
                    address_line = ?,
                    city = ?,
                    phone = ?,
                    latitude = ?,
                    longitude = ?,
                    is_active = ?,
                    password = ?
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getCode());
            ps.setString(2, entity.getName());
            if (entity.getAddressLine() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, entity.getAddressLine());
            }
            ps.setString(4, entity.getCity());
            if (entity.getPhone() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, entity.getPhone());
            }
            if (entity.getLatitude() == null) {
                ps.setNull(6, Types.NUMERIC);
            } else {
                ps.setBigDecimal(6, entity.getLatitude());
            }
            if (entity.getLongitude() == null) {
                ps.setNull(7, Types.NUMERIC);
            } else {
                ps.setBigDecimal(7, entity.getLongitude());
            }
            ps.setBoolean(8, entity.getIsActive() != null ? entity.getIsActive() : true);
            if (entity.getPassword() == null) {
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(9, entity.getPassword());
            }
            ps.setLong(10, entity.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM hospital WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Hospital mapRow(ResultSet rs) throws SQLException {
        Hospital h = new Hospital();
        h.setId(rs.getLong("id"));
        h.setCode(rs.getString("code"));
        h.setName(rs.getString("name"));
        h.setAddressLine(rs.getString("address_line"));
        h.setCity(rs.getString("city"));
        h.setPhone(rs.getString("phone"));

        BigDecimal lat = rs.getBigDecimal("latitude");
        BigDecimal lon = rs.getBigDecimal("longitude");
        h.setLatitude(lat);
        h.setLongitude(lon);

        h.setIsActive(rs.getBoolean("is_active"));
        h.setPassword(rs.getString("password"));
        h.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        h.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return h;
    }

    public Hospital findByCodeAndPassword(String code, String password) throws SQLException {
        String sql = """
                SELECT id, code, name, address_line, city, phone, latitude, longitude, is_active, password, created_at, updated_at
                FROM hospital
                WHERE code = ? AND password = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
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
