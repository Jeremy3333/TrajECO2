package com.example.trajeco.repository;

import com.example.trajeco.entity.VehicleEmission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleEmissionRepository extends JpaRepository<VehicleEmission, String> {
}