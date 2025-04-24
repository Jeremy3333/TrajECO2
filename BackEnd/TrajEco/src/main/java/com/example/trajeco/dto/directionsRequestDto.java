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
    String mode, //// Mode of transportation (e.g., "driving", "walking", "bicycling", "transit")
    String transitMode, // Optional, if selected mode is "tansit" this is for specifying the type of transit (bus, subway, etc.)
    String VehicleType // Optional, if not selected goes to the default value. this filed spesifies the type of vehicle used for the emission calculation (Ebike , Ebus, etc.)
) {
    public directionsRequestDto(String point1, String point2, String mode) {
        this(point1, point2, mode, null, null); // Default constructor without transitMode and VehicleType
    }
}
