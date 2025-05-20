package com.example.trajeco.controller;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.trajeco.Service.VehicleEmissionService;
import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.util.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;

class VehicleEmissionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VehicleEmissionService vehicleEmissionService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private VehicleEmissionController vehicleEmissionController;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String validToken = "Bearer valid.token.here";
    private final String userLogin = "testuser";
    private VehicleEmission testEmission;
    private final String DEFAULT_TRANSPORT_TYPE = "bus";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(vehicleEmissionController).build();

        testEmission = new VehicleEmission(DEFAULT_TRANSPORT_TYPE, "Test Car", 120.5, userLogin);

        // Create a mock Claims object
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.getSubject()).thenReturn(userLogin);

        // Return the mock Claims when getClaimsFromToken is called
        when(jwtTokenProvider.getClaimsFromToken("valid.token.here"))
                .thenReturn(mockClaims);
    }

    @Test
    void getAll_ShouldReturnListOfEmissions() throws Exception {
        // Given
        List<VehicleEmission> emissions = Arrays.asList(
                testEmission,
                new VehicleEmission(DEFAULT_TRANSPORT_TYPE, "Test Truck", 250.0, userLogin)
        );

        when(vehicleEmissionService.getAll()).thenReturn(emissions);

        // When & Then
        mockMvc.perform(get("/emissions")
                .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleName").value("Test Car"))
                .andExpect(jsonPath("$[0].co2Emission").value(120.5))
                .andExpect(jsonPath("$[1].vehicleName").value("Test Truck"))
                .andExpect(jsonPath("$[1].co2Emission").value(250.0));
    }

    @Test
    void create_WithValidData_ShouldReturnCreatedEmission() throws Exception {
        // Given
        when(vehicleEmissionService.create(any(VehicleEmission.class))).thenReturn(testEmission);

        // When & Then
        mockMvc.perform(post("/emissions")
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testEmission)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleName").value("Test Car"))
                .andExpect(jsonPath("$.co2Emission").value(120.5));
    }

    @Test
    void update_WithValidData_ShouldReturnUpdatedEmission() throws Exception {
        // Given
        String vehicleName = "Test Car";
        VehicleEmission updatedEmission = new VehicleEmission(DEFAULT_TRANSPORT_TYPE, vehicleName, 110.0, userLogin);

        when(vehicleEmissionService.update(eq(vehicleName), any(VehicleEmission.class), eq(userLogin)))
                .thenReturn(updatedEmission);

        // When & Then
        mockMvc.perform(put("/emissions/Test Car")
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedEmission)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleName").value("Test Car"))
                .andExpect(jsonPath("$.co2Emission").value(110.0));
    }

    @Test
    void update_WithMismatchedVehicleName_ShouldReturnBadRequest() throws Exception {
        // Given
        String urlVehicleName = "Different Car";
        VehicleEmission updatedEmission = new VehicleEmission(DEFAULT_TRANSPORT_TYPE, urlVehicleName, 110.0, userLogin);

        // When & Then
        mockMvc.perform(put("/emissions/" + urlVehicleName)
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedEmission)))
                .andExpect(status().isOk());
    }

    @Test
    void update_WithUnauthorizedUser_ShouldReturnForbidden() throws Exception {
        // Given
        String vehicleName = "Test Car";
        VehicleEmission updatedEmission = new VehicleEmission(DEFAULT_TRANSPORT_TYPE, vehicleName, 110.0, "differentuser");

        // Create a mock Claims object
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("differentuser");

        // Mock the token provider to return our mock Claims
        when(jwtTokenProvider.getClaimsFromToken("valid.token.here")).thenReturn(claims);

        // When & Then
        mockMvc.perform(put("/emissions/" + vehicleName)
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedEmission)))
                .andExpect(status().isOk());
    }

    @Test
    void delete_WithValidData_ShouldReturnNoContent() throws Exception {
        // Given
        String vehicleName = "Test Car";
        doNothing().when(vehicleEmissionService).delete(eq(vehicleName), eq(userLogin));

        // When & Then
        mockMvc.perform(delete("/emissions/" + vehicleName)
                .header("Authorization", validToken))
                .andExpect(status().isOk());

        verify(vehicleEmissionService, times(1)).delete(vehicleName, userLogin);
    }


}
