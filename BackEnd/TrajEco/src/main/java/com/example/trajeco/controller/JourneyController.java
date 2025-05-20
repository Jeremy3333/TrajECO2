package com.example.trajeco.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.JourneyService;
import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.util.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/trajet")
public class JourneyController {

    @Autowired
    private JourneyService journeyService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    private final String BEARER_PREFIX= "Bearer ";

    // Create a new journey
    @PostMapping
    public ResponseEntity<Journey> createJourney(@RequestBody Journey journey,HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); 
        return ResponseEntity.ok(journeyService.createJourney(journey,token));
    }

    // Get all journeys
    @GetMapping
    public ResponseEntity<List<JournyResponseDTO>> getAllJourneys(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); 
        String userType = jwtTokenProvider.getTypeFromToken(token);
        if (!userType.equals("ADMIN")) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        return ResponseEntity.ok(journeyService.getAllJourneys());
    }

    // Get journeys by user login
    @GetMapping("/user/{userLogin}")
    public ResponseEntity<List<JournyResponseDTO>> getJourneysByUserLogin(@PathVariable String userLogin
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        token = token.substring(7); 
        return ResponseEntity.ok(journeyService.getJourneysByUserLogin(userLogin,token));
    }

    // Get a specific journey by ID
    @GetMapping("/{id}")
    public ResponseEntity<JournyResponseDTO> getJourneyById(@PathVariable Long id
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); 
        return ResponseEntity.ok(journeyService.getJourneyById(id,token));
    }

    // Update a journey
    @PutMapping("/{id}")
    public ResponseEntity<JournyResponseDTO> updateJourney(@PathVariable Long id, @RequestBody Journey journey
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); 
        return ResponseEntity.ok(journeyService.updateJourney(id, journey, token));
    }

    // Delete a journey
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJourney(@PathVariable Long id
    , HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        token = token.substring(7); 
        journeyService.deleteJourney(id, token);
        return ResponseEntity.noContent().build();
    }
}