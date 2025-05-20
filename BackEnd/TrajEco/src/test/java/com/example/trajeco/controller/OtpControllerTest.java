package com.example.trajeco.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.trajeco.Service.OtpService;
import com.example.trajeco.model.OtpRequest;
import com.example.trajeco.model.OtpVerificationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

class OtpControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private OtpController otpController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(otpController).build();
    }

    @Test
    void sendOtp_Success() throws Exception {
        // Given
        String email = "test@example.com";
        OtpRequest request = new OtpRequest();
        request.setEmail(email);

        // When
        when(otpService.sendOtp(email)).thenReturn(true);

        // Then
        mockMvc.perform(post("/api/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OTP sent successfully to " + email));
    }

    @Test
    void sendOtp_Failure() throws Exception {
        // Given
        String email = "test@example.com";
        OtpRequest request = new OtpRequest();
        request.setEmail(email);

        // When
        when(otpService.sendOtp(email)).thenReturn(false);

        // Then
        mockMvc.perform(post("/api/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Failed to send OTP. Please try again."));
    }

    @Test
    void sendOtp_InvalidEmail() throws Exception {
        // Given
        String invalidEmail = "invalid-email";
        OtpRequest request = new OtpRequest();
        request.setEmail(invalidEmail);

        // Then (validation will fail before service is called)
        mockMvc.perform(post("/api/otp/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyOtp_Success() throws Exception {
        // Given
        String email = "test@example.com";
        String otp = "123456";
        OtpVerificationRequest request = new OtpVerificationRequest();
        request.setEmail(email);
        request.setOtp(otp);

        // When
        when(otpService.verifyOtp(email, otp)).thenReturn(true);

        // Then
        mockMvc.perform(post("/api/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OTP verified successfully"));
    }

    @Test
    void verifyOtp_InvalidOtp() throws Exception {
        // Given
        String email = "test@example.com";
        String invalidOtp = "000000";
        OtpVerificationRequest request = new OtpVerificationRequest();
        request.setEmail(email);
        request.setOtp(invalidOtp);

        // When
        when(otpService.verifyOtp(email, invalidOtp)).thenReturn(false);

        // Then
        mockMvc.perform(post("/api/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired OTP"));
    }

    @Test
    void verifyOtp_MissingFields() throws Exception {
        // Given - Missing OTP field
        String requestJson = "{\"email\":\"test@example.com\"}";

        // Then
        mockMvc.perform(post("/api/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyOtp_EmptyFields() throws Exception {
        // Given - Empty email and OTP
        OtpVerificationRequest request = new OtpVerificationRequest();
        request.setEmail("");
        request.setOtp("");

        // Then
        mockMvc.perform(post("/api/otp/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
