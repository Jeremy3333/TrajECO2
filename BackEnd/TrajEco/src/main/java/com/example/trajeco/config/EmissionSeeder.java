package com.example.trajeco.config;

import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.repository.VehicleEmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class EmissionSeeder implements CommandLineRunner {

    @Autowired
    private VehicleEmissionRepository vehicleEmissionRepository;

    @Override
    public void run(String... args) throws Exception {
        // List of vehicle types and their CO2 emissions
        List<VehicleEmission> vehicleEmissions = Arrays.asList(
            new VehicleEmission("walking", 0, "ADMIN"),
            new VehicleEmission("bicycling", 0, "ADMIN"),
            new VehicleEmission("TGV", 0.03, "ADMIN"),
            new VehicleEmission("tram", 0.04, "ADMIN"),
            new VehicleEmission("subway", 0.04, "ADMIN"),
            new VehicleEmission("Intercités", 0.09, "ADMIN"),
            new VehicleEmission("RER ou Transilien", 0.10, "ADMIN"),
            new VehicleEmission("Ebicycling", 0.11, "ADMIN"),
            new VehicleEmission("Ebus", 0.22, "ADMIN"),
            new VehicleEmission("trottinette", 0.25, "ADMIN"),
            new VehicleEmission("TER", 0.28, "ADMIN"),
            new VehicleEmission("scooter", 0.76, "ADMIN"),
            new VehicleEmission("Edriving", 1.03, "ADMIN"),
            new VehicleEmission("bus", 1.13, "ADMIN"),
            new VehicleEmission("bus (GNV)", 1.22, "ADMIN"),
            new VehicleEmission("moto", 1.91, "ADMIN"),
            new VehicleEmission("driving", 2.18, "ADMIN"),
            new VehicleEmission("vol", 2.59, "ADMIN")
        );

        // Save to the database if not already present
        for (VehicleEmission emission : vehicleEmissions) {
            if (!vehicleEmissionRepository.existsById(emission.getVehicleName())) {
                vehicleEmissionRepository.save(emission);
            }
        }
    }
}