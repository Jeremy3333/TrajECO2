package com.example.trajeco.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.repository.JourneyRepository;
import com.example.trajeco.util.JwtTokenProvider;

@Service
public class JourneyService {

    private final String LOGIN_TOKEN_MISMATCH_ERROR = "User login does not match the token.";
    private final String JOUNREY_NOTFOUND = "Journey not found";

    @Autowired
    private JourneyRepository journeyRepository;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // Create a new journey
    public Journey createJourney(Journey journey, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        if(!login.equals(journey.getUser().getLogin())) {
            throw new IllegalArgumentException(LOGIN_TOKEN_MISMATCH_ERROR);
        }
        return journeyRepository.save(journey);
    }

    // Get all journeys
    public List<JournyResponseDTO> getAllJourneys() {
        List<Journey> j = journeyRepository.findAll();
        return j.stream().map(JournyResponseDTO::new).toList();
    }

    // Get journeys by user login
    public List<JournyResponseDTO> getJourneysByUserLogin(String userLogin, String token) {
        
        String login = jwtTokenProvider.getLoginFromToken(token);
        Boolean equal = login.equals(userLogin);
        if(!equal){
            throw new IllegalArgumentException(LOGIN_TOKEN_MISMATCH_ERROR);
        }
        System.out.println("User login matches the token.");
        List<Journey> j = journeyRepository.findByUserLogin(userLogin);
        return j.stream().map(JournyResponseDTO::new).toList();
    }

    // Get a specific journey by ID
    public JournyResponseDTO getJourneyById(Long id, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        Journey journey = journeyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(JOUNREY_NOTFOUND));
        if(!login.equals(journey.getUser().getLogin())){
            throw new IllegalArgumentException(LOGIN_TOKEN_MISMATCH_ERROR);
        }
        return new JournyResponseDTO(journey);
    }

    // Update a journey
    public JournyResponseDTO updateJourney(Long id, Journey updatedJourney, String token) {
        String login = jwtTokenProvider.getLoginFromToken(token);
        Journey existingJourney = journeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException(JOUNREY_NOTFOUND));
        if(!login.equals(existingJourney.getUser().getLogin())){
            throw new IllegalArgumentException(LOGIN_TOKEN_MISMATCH_ERROR);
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
        Journey journey = journeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException(JOUNREY_NOTFOUND));
        if(!login.equals(journey.getUser().getLogin())) {
            throw new IllegalArgumentException(LOGIN_TOKEN_MISMATCH_ERROR);
        }
        if (!journeyRepository.existsById(id)) {
            throw new IllegalArgumentException(JOUNREY_NOTFOUND);
        }
        journeyRepository.deleteById(id);
    }
}