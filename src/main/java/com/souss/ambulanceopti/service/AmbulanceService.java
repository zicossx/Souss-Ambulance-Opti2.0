package com.souss.ambulanceopti.service;

import com.souss.ambulanceopti.model.Ambulance;
import com.souss.ambulanceopti.model.AmbulanceStatus;
import com.souss.ambulanceopti.repository.AmbulanceRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AmbulanceService {

    private final AmbulanceRepository ambulanceRepository;

    public AmbulanceService() {
        this(new AmbulanceRepository());
    }

    public AmbulanceService(AmbulanceRepository ambulanceRepository) {
        this.ambulanceRepository = ambulanceRepository;
    }

    public Ambulance findById(UUID id) throws SQLException {
        return ambulanceRepository.findById(id);
    }

    public List<Ambulance> findAll() throws SQLException {
        return ambulanceRepository.findAll();
    }

    public Ambulance create(Ambulance ambulance) throws SQLException {
        return ambulanceRepository.insert(ambulance);
    }

    public void update(Ambulance ambulance) throws SQLException {
        ambulanceRepository.update(ambulance);
    }

    public void delete(UUID id) throws SQLException {
        ambulanceRepository.delete(id);
    }

    public List<Ambulance> getAllAmbulances() throws SQLException {
        return ambulanceRepository.findAll();
    }

    public List<Ambulance> getAvailableAmbulances() throws SQLException {
        List<Ambulance> all = ambulanceRepository.findAll();
        List<Ambulance> available = new ArrayList<>();
        for (Ambulance ambulance : all) {
            if (AmbulanceStatus.AVAILABLE.equals(ambulance.getStatus())) {
                available.add(ambulance);
            }
        }
        return available;
    }
}
