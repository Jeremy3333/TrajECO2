package com.example.trajeco.controller;

import com.example.trajeco.Service.JourneyService;
import com.example.trajeco.dto.JournyRequestDTO;
import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.util.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trajet")
public class JourneyController {

    @Autowired
    private JourneyService journeyService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // Create a new journey
    @PostMapping
    public ResponseEntity<JournyResponseDTO> createJourney(@RequestBody JournyRequestDTO journey,HttpServletRequest request,
        @RequestHeader("Authorization") String token) {
        
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); // Remove "Bearer " prefix
        return ResponseEntity.ok(journeyService.createJourney(journey,token));
    }

    // Get all journeys
    @GetMapping
    public ResponseEntity<List<JournyResponseDTO>> getAllJourneys(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); // Remove "Bearer " prefix
        String userType = jwtTokenProvider.getTypeFromToken(token);
        if (!userType.equals("ADMIN")) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        return ResponseEntity.ok(journeyService.getAllJourneys());
    }

    // Get journeys by user login
    @GetMapping("/me")
    public ResponseEntity<List<JournyResponseDTO>> getJourneysByUserLogin( HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        token = token.substring(7); // Remove "Bearer " prefix
        return ResponseEntity.ok(journeyService.getJourneysByUserLogin(token));
    }

    // Get a specific journey by ID
    @GetMapping("/{id}")
    public ResponseEntity<JournyResponseDTO> getJourneyById(@PathVariable Long id
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); // Remove "Bearer " prefix
        return ResponseEntity.ok(journeyService.getJourneyById(id,token));
    }

    // Update a journey
    @PutMapping("/{id}")
    public ResponseEntity<JournyResponseDTO> updateJourney(@PathVariable Long id, @RequestBody Journey journey
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); // Remove "Bearer " prefix
        return ResponseEntity.ok(journeyService.updateJourney(id, journey, token));
    }

    // Delete a journey
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJourney(@PathVariable Long id
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); // Remove "Bearer " prefix
        journeyService.deleteJourney(id, token);
        return ResponseEntity.noContent().build();
    }
}