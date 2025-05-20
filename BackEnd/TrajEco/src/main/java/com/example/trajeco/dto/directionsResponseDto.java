package com.example.trajeco.dto;
import java.util.List;




public record directionsResponseDto(
    int numberOfRoutes,
    String distance,
    String duration,
    String transportMode,
    double co2Emission,
    int numberOfSteps,
    List<StepInfo> steps,
    String encodedPolyline
) {
    public static record StepInfo(
        String mode,
        String distance,
        String duration,
        String instructions
    ) {}
}
