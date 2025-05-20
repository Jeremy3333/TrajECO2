package com.example.trajeco.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.exception.NotFoundException;
import com.example.trajeco.repository.VehicleEmissionRepository;

@Component
public class EmissionProvider {

    @Autowired
    private VehicleEmissionRepository vehicleEmissionRepository;

    /**
     * Calculates the CO2 emissions for a given vehicle type, time, and distance.
     *
     * @param vehicleType The type of the vehicle.
     * @param time        The time of the journey (in hours).
     * @param distance    The distance of the journey (in kilometers).
     * @return The calculated CO2 emissions (in kilograms).
     */
    public double calculateEmission(String vehicleType, String time, String distance , String modeOfTransport) {

        String resolvedVehicleType = vehicleType != null ? vehicleType : modeOfTransport;
        // Parse the distance and time to numeric values
        if(modeOfTransport.equals("walking") || (modeOfTransport.equals("bicycling")&& resolvedVehicleType.equals("Ebicycling") )) {
            return 0.0;
        }

        double distanceInKm;
        if (distance.toLowerCase().contains("mi")) {
            distanceInKm = Double.parseDouble(distance.replaceAll("[^0-9.]", "")) * 1.60934; // Convert miles to kilometers
        } else {
            distanceInKm = Double.parseDouble(distance.replaceAll("[^0-9.]", "")); // Assume distance is in kilometers
        }

        // Convert the time string into hours as a double
        double timeInHours = parseTimeToHours(time);


        // Calculate the average speed in km/h
        double averageSpeed = distanceInKm / timeInHours;


        

        // Fetch the CO2 emission rate for the given vehicle type
        VehicleEmission vehicleEmission = vehicleEmissionRepository.findById(resolvedVehicleType)
                .orElseThrow(() -> new NotFoundException("Vehicle type not found: " + resolvedVehicleType));

        double baseCo2EmissionRate = vehicleEmission.getCo2Emission()/ 10.0; 
       

        // Adjust emission based on speed
        double speedFactor = getSpeedFactor(averageSpeed);
        double adjustedEmissionRate = baseCo2EmissionRate * speedFactor;

        // Total emission in kg
        double totalEmission = (adjustedEmissionRate * distanceInKm);

        return totalEmission;
    }


    protected double parseTimeToHours(String time) {
        double timeInHours = 0.0;
        String[] parts = time.split(" ");
        for (int i = 0; i < parts.length; i += 2) {
            int value = Integer.parseInt(parts[i]);
            String unit = parts[i + 1];
            if (unit.startsWith("day")) {
                timeInHours += value * 24;
            } else if (unit.startsWith("hour")) {
                timeInHours += value;
            } else if (unit.startsWith("min")) {
                timeInHours += value / 60.0;
            }
        }
        return timeInHours;
    }


    protected double getSpeedFactor(double speed) {
        if (speed < 30) return 1.3;
        if (speed < 50) return 1.1;
        if (speed <= 80) return 1.0;
        if (speed <= 100) return 1.2;
        if (speed <= 130) return 1.4;
        return 1.6;
    }

    
    /**
     * Parse time string to hours.
     * 
     * @param time string in format "X days Y hours Z min"
     * @return time in hours
     */
    
    //refrence from https://www.researchgate.net/figure/Relationship-of-fuel-consumption-and-CO-2-emissions-with-vehicle-speed_fig1_46444074
}