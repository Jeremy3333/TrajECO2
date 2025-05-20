package com.example.trajeco.Service;

import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.repository.VehicleEmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleEmissionService {

    @Autowired
    private VehicleEmissionRepository repository;

    public List<VehicleEmission> getAll() {
        return repository.findAll();
    }

    public VehicleEmission create(VehicleEmission vehicleEmission) {
        if (repository.existsById(vehicleEmission.getVehicleName())) {
            throw new IllegalArgumentException("Vehicle already exists");
        }
        System.out.println("Creating vehicle emission: " + vehicleEmission);
        return repository.save(vehicleEmission);
    }

    public VehicleEmission update(String vehicleName, VehicleEmission updatedEmission, String userLogin) {
        VehicleEmission existing = repository.findById(vehicleName)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        if (!existing.getUserLogin().equals(userLogin)) {
            throw new SecurityException("You are not authorized to modify this entry.");
        }
        existing.setCo2Emission(updatedEmission.getCo2Emission());
        return repository.save(existing);
    }

    public void delete(String vehicleName, String userLogin) {
        VehicleEmission existing = repository.findById(vehicleName)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        if (!existing.getUserLogin().equals(userLogin)) {
            throw new SecurityException("You are not authorized to delete this entry.");
        }
        repository.delete(existing);
    }
}