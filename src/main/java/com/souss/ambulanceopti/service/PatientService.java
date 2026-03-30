package com.souss.ambulanceopti.service;

import com.souss.ambulanceopti.model.Patient;
import com.souss.ambulanceopti.repository.PatientRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService() {
        this(new PatientRepository());
    }

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient findById(UUID id) throws SQLException {
        return patientRepository.findById(id);
    }

    public List<Patient> findAll() throws SQLException {
        return patientRepository.findAll();
    }

    public Patient create(Patient patient) throws SQLException {
        return patientRepository.insert(patient);
    }

    public void update(Patient patient) throws SQLException {
        patientRepository.update(patient);
    }

    public void delete(UUID id) throws SQLException {
        patientRepository.delete(id);
    }
}
