package com.example.trajeco.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.trajeco.Service.MapService;
import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.dto.directionsResponseDto;
import com.example.trajeco.dto.geoCoordsResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {
    @Mock
    private MapService mapService;

    @InjectMocks
    private MapController mapController;

    // GeoCoords Tests
    @Test
    void geoCoords_ValidAddress_ReturnsOk() {
        geoCoordsResponseDTO expectedDto = new geoCoordsResponseDTO("lat", "lon", "name", "display_name");
        ResponseEntity<geoCoordsResponseDTO> expectedResponse = ResponseEntity.ok(expectedDto);

        when(mapService.getGeoCoordinates(any(addressDTO.class))).thenReturn(expectedResponse);

        ResponseEntity<geoCoordsResponseDTO> actualResponse = mapController.geoCoords(new addressDTO("Valid Address"));

        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
        assertEquals(expectedDto, actualResponse.getBody());
        verify(mapService).getGeoCoordinates(any(addressDTO.class));
    }

    @Test
    void geoCoords_InvalidAddress_ReturnsBadRequest() {
        addressDTO invalidAddress = new addressDTO("");
        ResponseEntity<geoCoordsResponseDTO> expectedResponse = ResponseEntity.badRequest().build();

        when(mapService.getGeoCoordinates(invalidAddress)).thenReturn(expectedResponse);

        ResponseEntity<geoCoordsResponseDTO> actualResponse = mapController.geoCoords(invalidAddress);

        assertEquals(HttpStatus.BAD_REQUEST, actualResponse.getStatusCode());
        verify(mapService).getGeoCoordinates(invalidAddress);
    }

    @Test
    void geoCoords_ServiceError_ReturnsInternalServerError() {
        addressDTO address = new addressDTO("Error Address");
        ResponseEntity<geoCoordsResponseDTO> expectedResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        when(mapService.getGeoCoordinates(address)).thenReturn(expectedResponse);

        ResponseEntity<geoCoordsResponseDTO> actualResponse = mapController.geoCoords(address);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, actualResponse.getStatusCode());
        verify(mapService).getGeoCoordinates(address);
    }

    // GetDirections Tests
    @Test
    void getDirections_ValidRequest_ReturnsOk() throws IOException, InterruptedException {
        directionsRequestDto request = new directionsRequestDto("p1", "p2", "mode", "transit", "vehicle");
        directionsResponseDto expectedDto = new directionsResponseDto(3, "dist", "duration", "transport", 23, 43, new ArrayList<>(), "polyline");

        when(mapService.getDirection(any(directionsRequestDto.class))).thenReturn(expectedDto);

        ResponseEntity<directionsResponseDto> response = mapController.getDirections(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());
    }

    @Test
    void getDirections_IllegalArgument_ReturnsBadRequest() throws Exception {
        directionsRequestDto request = new directionsRequestDto("p1", "p2", "invalid", "transit", "vehicle");

        when(mapService.getDirection(any())).thenThrow(new IllegalArgumentException("Invalid argument"));

        ResponseEntity<directionsResponseDto> response = mapController.getDirections(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getDirections_IOException_ReturnsInternalServerError() throws Exception {
        directionsRequestDto request = new directionsRequestDto("p1", "p2", "mode", "transit", "vehicle");

        when(mapService.getDirection(any())).thenThrow(new IOException("IO error"));

        ResponseEntity<directionsResponseDto> response = mapController.getDirections(request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getDirections_InterruptedException_ReturnsInternalServerErrorAndInterruptsThread() throws Exception {
        directionsRequestDto request = new directionsRequestDto("p1", "p2", "mode", "transit", "vehicle");

        when(mapService.getDirection(any())).thenThrow(new InterruptedException("Interrupted"));

        try {
            ResponseEntity<directionsResponseDto> response = mapController.getDirections(request);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNull(response.getBody());
            assertTrue(Thread.interrupted(), "Thread should be interrupted after handling InterruptedException");
        } finally {
            // Ensure interrupted status is cleared to avoid affecting other tests
            Thread.interrupted();
        }
    }
}