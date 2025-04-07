package com.example.trajeco.dto;

/**
 * DTO for the response from the geoCoords API.
 * @param lat String latitude
 * @param lon String longitude
 * @param name String name
 * @param display_name String display name (formatted address)
 */
public record GeoCoordsResponseDTO(
        String lat,
        String lon,
        String name,
        String display_name
) {
}
