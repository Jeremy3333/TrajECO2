package com.example.trajeco.dto;

import com.example.trajeco.entity.Journey;

public record JournyResponseDTO(
    long id,
    String departurePoint,
    String arrivalPoint,
    String modeOfTransport,
    String time,
    double co2Emissions
) {
    public JournyResponseDTO(Journey journy) {
        this(
            journy.getId(),
            journy.getDeparturePoint(),
            journy.getArrivalPoint(),
            journy.getModeOfTransport(),
            journy.getTime(),
            journy.getCo2Emissions()
        );
    }
}
