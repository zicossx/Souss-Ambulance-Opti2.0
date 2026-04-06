package com.souss.ambulanceopti.repository;

import com.souss.ambulanceopti.model.Patient;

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

public class PatientRepository implements CrudRepository<Patient, UUID> {

    @Override
    public Patient findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, birth_date, age, national_id, phone, emergency_contact, blood_type, allergies, password, created_at, updated_at
                FROM patient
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
    public List<Patient> findAll() throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, birth_date, age, national_id, phone, emergency_contact, blood_type, allergies, password, created_at, updated_at
                FROM patient
                ORDER BY last_name, first_name
                """;

        List<Patient> result = new ArrayList<>();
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
    public Patient insert(Patient entity) throws SQLException {
        String sql = """
                INSERT INTO patient (first_name, last_name, birth_date, age, national_id, phone, emergency_contact, blood_type, allergies, password)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());

            LocalDate birthDate = entity.getBirthDate();
            if (birthDate == null) {
                ps.setNull(3, Types.DATE);
            } else {
                ps.setObject(3, birthDate);
            }

            if (entity.getAge() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, entity.getAge());
            }

            if (entity.getNationalId() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, entity.getNationalId());
            }

            if (entity.getPhone() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, entity.getPhone());
            }

            if (entity.getEmergencyContact() == null) {
                ps.setNull(7, Types.VARCHAR);
            } else {
                ps.setString(7, entity.getEmergencyContact());
            }

            if (entity.getBloodType() == null) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, entity.getBloodType());
            }

            if (entity.getAllergies() == null) {
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(9, entity.getAllergies());
            }

            if (entity.getPassword() == null) {
                ps.setNull(10, Types.VARCHAR);
            } else {
                ps.setString(10, entity.getPassword());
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
    public void update(Patient entity) throws SQLException {
        String sql = """
                UPDATE patient
                SET first_name = ?,
                    last_name = ?,
                    birth_date = ?,
                    age = ?,
                    national_id = ?,
                    phone = ?,
                    emergency_contact = ?,
                    blood_type = ?,
                    allergies = ?,
                    password = ?
                WHERE id = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());

            if (entity.getBirthDate() == null) {
                ps.setNull(3, Types.DATE);
            } else {
                ps.setObject(3, entity.getBirthDate());
            }

            if (entity.getAge() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, entity.getAge());
            }

            if (entity.getNationalId() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, entity.getNationalId());
            }

            if (entity.getPhone() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, entity.getPhone());
            }

            if (entity.getEmergencyContact() == null) {
                ps.setNull(7, Types.VARCHAR);
            } else {
                ps.setString(7, entity.getEmergencyContact());
            }

            if (entity.getBloodType() == null) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, entity.getBloodType());
            }

            if (entity.getAllergies() == null) {
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(9, entity.getAllergies());
            }

            if (entity.getPassword() == null) {
                ps.setNull(10, Types.VARCHAR);
            } else {
                ps.setString(10, entity.getPassword());
            }

            ps.setObject(11, entity.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM patient WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        }
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId((UUID) rs.getObject("id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setBirthDate(rs.getObject("birth_date", LocalDate.class));
        int age = rs.getInt("age");
        if (!rs.wasNull()) {
            p.setAge(age);
        }
        p.setNationalId(rs.getString("national_id"));
        p.setPhone(rs.getString("phone"));
        p.setEmergencyContact(rs.getString("emergency_contact"));
        p.setBloodType(rs.getString("blood_type"));
        p.setAllergies(rs.getString("allergies"));
        p.setPassword(rs.getString("password"));
        p.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        p.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return p;
    }

    public Patient findByPhoneAndPassword(String phone, String password) throws SQLException {
        String sql = """
                SELECT id, first_name, last_name, birth_date, age, national_id, phone, emergency_contact, blood_type, allergies, password, created_at, updated_at
                FROM patient
                WHERE phone = ? AND password = ?
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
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
