package com.example.trajeco.controller;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.trajeco.Service.JourneyService;
import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.util.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(JourneyController.class)
@AutoConfigureMockMvc(addFilters = false)
public class JourneyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JourneyService journeyService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void createJourney_MissingAuthorizationHeader_ReturnsUnauthorized() throws Exception {
        Journey journey = new Journey();
        mockMvc.perform(post("/trajet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(journey)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getJourneyById_MissingToken_ReturnsUnauthorized() throws Exception {
        Long id = 1L;
        mockMvc.perform(get("/trajet/{id}", id))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void createJourney_ValidToken_ReturnsCreatedJourney() throws Exception {
        Journey journey = new Journey();
        Journey savedJourney = new Journey();
        savedJourney.setId(1L);
        String validToken = "validToken";

        when(journeyService.createJourney(any(Journey.class), eq(validToken))).thenReturn(savedJourney);

        mockMvc.perform(post("/trajet")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(journey)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void getAllJourneys_AdminUser_ReturnsJourneys() throws Exception {
        String adminToken = "adminToken";
        Journey journey = new Journey();
        journey.setId(1L);
        journey.setDeparturePoint("Departure");
        journey.setArrivalPoint("Arrival");
        journey.setModeOfTransport("Car");
        journey.setTime("10:00");
        journey.setCo2Emissions(50.0);

        JournyResponseDTO dto = new JournyResponseDTO(journey);
        List<JournyResponseDTO> journeys = Collections.singletonList(dto);

        when(jwtTokenProvider.getTypeFromToken(adminToken)).thenReturn("ADMIN");
        when(journeyService.getAllJourneys()).thenReturn(journeys);

        mockMvc.perform(get("/trajet")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").exists());
    }

    @Test
    void getAllJourneys_NonAdminUser_ReturnsForbidden() throws Exception {
        String userToken = "userToken";

        when(jwtTokenProvider.getTypeFromToken(userToken)).thenReturn("USER");

        mockMvc.perform(get("/trajet")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void getJourneysByUserLogin_ValidToken_ReturnsJourneys() throws Exception {
        String userLogin = "user";
        String validToken = "validToken";

        Journey journey = new Journey();
        journey.setId(1L);
        journey.setDeparturePoint("Departure");
        journey.setArrivalPoint("Arrival");
        journey.setModeOfTransport("Car");
        journey.setTime("10:00");
        journey.setCo2Emissions(50.0);

        List<JournyResponseDTO> journeys = Collections.singletonList(new JournyResponseDTO(journey));

        when(journeyService.getJourneysByUserLogin(eq(userLogin), eq(validToken))).thenReturn(journeys);

        mockMvc.perform(get("/trajet/user/{userLogin}", userLogin)
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").exists());
    }

    @Test
    void getJourneyById_ValidToken_ReturnsJourney() throws Exception {
        Long id = 1L;

        Journey journey = new Journey();
        journey.setId(1L);
        journey.setDeparturePoint("Departure");
        journey.setArrivalPoint("Arrival");
        journey.setModeOfTransport("Car");
        journey.setTime("10:00");
        journey.setCo2Emissions(50.0);

        JournyResponseDTO dto = new JournyResponseDTO(journey);
        String validToken = "validToken";

        when(journeyService.getJourneyById(eq(id), eq(validToken))).thenReturn(dto);

        mockMvc.perform(get("/trajet/{id}", id)
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").exists());
    }

    @Test
    void updateJourney_ValidToken_ReturnsUpdatedJourney() throws Exception {
        Long id = 1L;
        Journey journey = new Journey();
        journey.setId(1L);
        journey.setDeparturePoint("Departure");
        journey.setArrivalPoint("Arrival");
        journey.setModeOfTransport("Car");
        journey.setTime("10:00");
        journey.setCo2Emissions(50.0);
        JournyResponseDTO dto = new JournyResponseDTO(journey);
        String validToken = "validToken";

        when(journeyService.updateJourney(eq(id), any(Journey.class), eq(validToken))).thenReturn(dto);

        mockMvc.perform(put("/trajet/{id}", id)
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(journey)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").exists());
    }


    @Test
    void deleteJourney_ValidToken_ReturnsNoContent() throws Exception {
        Long id = 1L;
        String validToken = "validToken";

        mockMvc.perform(delete("/trajet/{id}", id)
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }
}