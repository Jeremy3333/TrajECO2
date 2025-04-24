package com.example.trajeco.dto;

public record JournyRequestDTO(
    String departurePoint,
    String arrivalPoint,
    String modeOfTransport,
    String time,
    double co2Emissions
) {
    public String getDeparturePoint() {
        return departurePoint;
    }


    public String getArrivalPoint() {
        return arrivalPoint;
    }

    public String getModeOfTransport() {
        return modeOfTransport;
    }

    public String getTime() {
        return time;
    }

    public double getCo2Emissions() {
        return co2Emissions;
    }
}
// This DTO is used to transfer data related to a journey request in the application.