package com.example.trajeco.Service;

import com.example.trajeco.dto.JournyRequestDTO;
import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.entity.User;
import com.example.trajeco.repository.JourneyRepository;
import com.example.trajeco.repository.UserRepository;
import com.example.trajeco.util.JwtTokenProvider;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JourneyService {

    @Autowired
    private JourneyRepository journeyRepository;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private UserRepository userRepository;

    // Create a new journey
    public JournyResponseDTO createJourney(JournyRequestDTO journey, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        User user = userRepository.findById(login).orElseThrow(() -> new IllegalArgumentException("User not found."));
        Journey newJourney = new Journey();
        newJourney.setDeparturePoint(journey.getDeparturePoint());
        newJourney.setArrivalPoint(journey.getArrivalPoint());
        newJourney.setModeOfTransport(journey.getModeOfTransport());
        newJourney.setTime(journey.getTime());
        newJourney.setCo2Emissions(journey.getCo2Emissions());
        newJourney.setUser(user);
        journeyRepository.save(newJourney);
        return new JournyResponseDTO(newJourney);
    }

    // Get all journeys
    public List<JournyResponseDTO> getAllJourneys() {
        List<Journey> j = journeyRepository.findAll();
        return j.stream().map(JournyResponseDTO::new).toList();
    }

    // Get journeys by user login
    public List<JournyResponseDTO> getJourneysByUserLogin(String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        List<Journey> j = journeyRepository.findByUserLogin(login);
        return j.stream().map(JournyResponseDTO::new).toList();
    }

    // Get a specific journey by ID
    public JournyResponseDTO getJourneyById(Long id, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        Journey journey = journeyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Journey not found."));
        if(!login.equals(journey.getUser().getLogin())){
            throw new IllegalArgumentException("User login does not match the token.");
        }
        return new JournyResponseDTO(journey);
    }

    // Update a journey
    public JournyResponseDTO updateJourney(Long id, Journey updatedJourney, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        Journey existingJourney = journeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Journey not found."));
        if(!login.equals(existingJourney.getUser().getLogin())){
            throw new IllegalArgumentException("User login does not match the token.");
        }
        existingJourney.setDeparturePoint(updatedJourney.getDeparturePoint());
        existingJourney.setArrivalPoint(updatedJourney.getArrivalPoint());
        existingJourney.setModeOfTransport(updatedJourney.getModeOfTransport());
        existingJourney.setTime(updatedJourney.getTime());
        existingJourney.setCo2Emissions(updatedJourney.getCo2Emissions());
        return new JournyResponseDTO(journeyRepository.save(existingJourney));
        
    }

    // Delete a journey
    public void deleteJourney(Long id, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        Journey journey = journeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Journey not found."));
        if(!login.equals(journey.getUser().getLogin())) {
            throw new IllegalArgumentException("User login does not match the token.");
        }
        if (!journeyRepository.existsById(id)) {
            throw new IllegalArgumentException("Journey not found.");
        }
        journeyRepository.deleteById(id);
    }
}