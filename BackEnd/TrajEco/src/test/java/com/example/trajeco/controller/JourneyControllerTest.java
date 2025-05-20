package com.example.trajeco.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.trajeco.Service.JourneyService;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.util.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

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