package com.example.trajeco.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.MapService;
import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.dto.directionsResponseDto;
import com.example.trajeco.dto.geoCoordsResponseDTO;

import java.io.IOException;

@RestController
@RequestMapping("/map")
public class MapController {

    
    private final MapService mapService;

    // Constructor for dependency injection
    public MapController( MapService mapService) {
        this.mapService = mapService;
    }

    /**
     * Get the geographical coordinates of an address.
     * @param adresses addressDTO containing the address
     * @return ResponseEntity with the coordinates or an error response
     */
    @GetMapping(value = "geoCoords")
    public ResponseEntity<geoCoordsResponseDTO> geoCoords(@RequestBody addressDTO adresses) {
        return mapService.getGeoCoordinates(adresses);
    }

    /**
     * Get directions between two places.
     * @param request directionsRequestDto containing point1, point2, and mode
     * @return ResponseEntity with the directions or an error response
     */
    @GetMapping(value = "directions")
    public ResponseEntity<directionsResponseDto> getDirections(@RequestBody directionsRequestDto request) {
        directionsRequestDto directionsRequestDto = new directionsRequestDto(request.point1(), request.point2(), request.mode(), request.transitMode());
        directionsResponseDto directions;
        try {
            directions = mapService.getDirection(directionsRequestDto);

            return ResponseEntity.ok(directions);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            System.err.println("There has been an IOException: " + e.getMessage());
            return ResponseEntity.status(500).build();
        } catch (InterruptedException e) {
            System.err.println("There has been an InterruptedException: " + e.getMessage());
            Thread.currentThread().interrupt();
            return ResponseEntity.status(500).build();
        }
    }
}