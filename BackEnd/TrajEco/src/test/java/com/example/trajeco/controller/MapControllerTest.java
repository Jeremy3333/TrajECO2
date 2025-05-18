package com.example.trajeco.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.example.trajeco.Service.MapService;
import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.geoCoordsResponseDTO;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {
    @Mock
    private MapService mapService;
    private MapController mapController;

    @BeforeEach
    public void setUp() {
        mapController = new MapController(mapService);
    }



    @Test
    void geoCoordsWithNoBodyError400() {
        when(mapService.getGeoCoordinates(null)).thenReturn(ResponseEntity.badRequest().build());
        var response = mapController.geoCoords(null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithNullAddressError400() {
        addressDTO adresses = new addressDTO(null);
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.badRequest().build());
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithEmptyAddressError400() {
        addressDTO adresses = new addressDTO("");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.badRequest().build());
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsResponseIOExeptionError500() throws Exception {
        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.internalServerError().build());
        var response = mapController.geoCoords(adresses);
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void geoCoordsResponseInterruptedExceptionError500() throws Exception {
        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.internalServerError().build());
        var response = mapController.geoCoords(adresses);
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void geoCoordsMapperIOExceptionError500() throws Exception {
        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.internalServerError().build());
        var response = mapController.geoCoords(adresses);
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithValidAddress() throws Exception {
        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var geoCoordsResponse = new geoCoordsResponseDTO("37.422", "-122.084", "Googleplex", "Googleplex, Amphitheatre Parkway, Mountain View, CA");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.ok(geoCoordsResponse));
        var response = mapController.geoCoords(adresses);
        assertEquals(200, response.getStatusCode().value());
        var body = response.getBody();
        assertNotNull(body);
        assertEquals("37.422", body.lat());
        assertEquals("-122.084", body.lon());
    }

    @Test
    void geoCoordsWhenApiReturnsEmptyResponse() throws Exception {
        addressDTO adresses = new addressDTO("Invalid Address");
        when(mapService.getGeoCoordinates(adresses)).thenReturn(ResponseEntity.status(404).build());
        var response = mapController.geoCoords(adresses);
        assertEquals(404, response.getStatusCode().value());
    }
}