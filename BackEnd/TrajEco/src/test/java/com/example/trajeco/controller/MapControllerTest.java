package com.example.trajeco.controller;

import com.example.trajeco.dto.addressDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class MapControllerTest {
    @Test
    void geoCoordsWithNullAddressError400() {
        MapController mapController = new MapController();
        addressDTO adresses = new addressDTO(null);
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithEmptyAddressError400() {
        MapController mapController = new MapController();
        addressDTO adresses = new addressDTO("");
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithValidAddress() {
        MapController mapController = new MapController();
        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().lat());
        assertNotNull(response.getBody().lon());
        assertNotNull(response.getBody().name());
        assertNotNull(response.getBody().display_name());
    }
}