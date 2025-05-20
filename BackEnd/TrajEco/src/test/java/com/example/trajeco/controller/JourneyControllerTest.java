package com.example.trajeco.controller;

import com.example.trajeco.Service.JourneyService;
import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.util.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JourneyController.class)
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
}