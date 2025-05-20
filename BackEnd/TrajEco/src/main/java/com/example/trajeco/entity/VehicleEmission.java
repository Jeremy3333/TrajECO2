package com.example.trajeco.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicle_emissions")
public class VehicleEmission {

    //make a constructor with all arguments
    public VehicleEmission(String mode, String vehicleName, double co2Emission, String userLogin) {
        this.mode = mode;
        this.vehicleName = vehicleName;
        this.co2Emission = co2Emission;
        this.userLogin = userLogin;
    }

    public VehicleEmission() {
    }

    @Id
    @Column(name = "vehicle_name")
    private String vehicleName;

    @Column(nullable = false)
    private String mode;

    @Column(name = "co2_emission", nullable = false)
    private double co2Emission;

    @Column(name = "user_login", nullable = false)
    private String userLogin;

    // Getters and Setters
    public String getVehicleName() {
        return vehicleName;
    }

    public void setVehicleName(String vehicleName) {
        this.vehicleName = vehicleName;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public double getCo2Emission() {
        return co2Emission;
    }

    public void setCo2Emission(double co2Emission) {
        this.co2Emission = co2Emission;
    }

    public String getUserLogin() {
        return userLogin;
    }

    public void setUserLogin(String userLogin) {
        this.userLogin = userLogin;
    }
}
