package com.example.trajeco.dto;

/**
 * DTO for the directions request.
 * @param point1 String starting point
 * @param point2 String destination point
 * @param mode String mode of transportation
 * @param transitMode Optional transit mode
 */
public record directionsRequestDto(
    String point1,
    String point2,
    String mode,
    String transitMode // Optional, can be null
) {
}
