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
    @PostMapping(value = "directions")
    public ResponseEntity<directionsResponseDto> getDirections(@RequestBody directionsRequestDto request) {
        directionsRequestDto directionsRequestDto = new directionsRequestDto(request.point1(), request.point2(), 
                request.mode(), request.transitMode(),request.VehicleType());
        directionsResponseDto directions = mapService.getDirection(directionsRequestDto);
        if (directions != null) {
            return ResponseEntity.ok(directions);
        } else {
            return ResponseEntity.status(500).body(null);
        }
    }
}