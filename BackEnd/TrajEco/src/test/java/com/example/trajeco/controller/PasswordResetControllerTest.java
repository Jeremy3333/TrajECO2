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

import com.example.trajeco.Service.UserService;
import com.example.trajeco.model.OtpRequest;
import com.example.trajeco.model.PasswordResetRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

class PasswordResetControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private PasswordResetController passwordResetController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(passwordResetController).build();
    }

    @Test
    void requestPasswordReset_Success() throws Exception {
        // Given
        String email = "test@example.com";
        OtpRequest request = new OtpRequest();
        request.setEmail(email);

        // When
        when(userService.initiatePasswordReset(email)).thenReturn(true);

        // Then
        mockMvc.perform(post("/api/password/reset-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password reset OTP sent successfully to " + email));
    }

    @Test
    void requestPasswordReset_EmailNotRegistered() throws Exception {
        // Given
        String email = "nonexistent@example.com";
        OtpRequest request = new OtpRequest();
        request.setEmail(email);

        // When
        when(userService.initiatePasswordReset(email)).thenReturn(false);

        // Then
        mockMvc.perform(post("/api/password/reset-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Failed to send OTP. Email may not be registered."));
    }

    @Test
    void requestPasswordReset_InvalidEmail() throws Exception {
        // Given
        String invalidEmail = "invalid-email";
        OtpRequest request = new OtpRequest();
        request.setEmail(invalidEmail);

        // Then (validation will fail before service is called)
        mockMvc.perform(post("/api/password/reset-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completePasswordReset_Success() throws Exception {
        // Given
        String email = "test@example.com";
        String otp = "123456";
        String newPassword = "newSecurePassword123";
        
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail(email);
        request.setOtp(otp);
        request.setNewPassword(newPassword);

        // When
        when(userService.resetPassword(email, otp, newPassword)).thenReturn(true);

        // Then
        mockMvc.perform(post("/api/password/reset-complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password has been reset successfully"));
    }

    @Test
    void completePasswordReset_InvalidOtp() throws Exception {
        // Given
        String email = "test@example.com";
        String invalidOtp = "000000";
        String newPassword = "newSecurePassword123";
        
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail(email);
        request.setOtp(invalidOtp);
        request.setNewPassword(newPassword);

        // When
        when(userService.resetPassword(email, invalidOtp, newPassword)).thenReturn(false);

        // Then
        mockMvc.perform(post("/api/password/reset-complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired OTP"));
    }

    @Test
    void completePasswordReset_WeakPassword() throws Exception {
        // Given
        String email = "test@example.com";
        String otp = "123456";
        String weakPassword = "123"; // Too short
        
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail(email);
        request.setOtp(otp);
        request.setNewPassword(weakPassword);

        // Then (validation will fail before service is called)
        mockMvc.perform(post("/api/password/reset-complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completePasswordReset_MissingFields() throws Exception {
        // Given - Missing newPassword field
        String requestJson = "{\"email\":\"test@example.com\",\"otp\":\"123456\"}";

        // Then
        mockMvc.perform(post("/api/password/reset-complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completePasswordReset_EmptyFields() throws Exception {
        // Given - Empty fields
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("");
        request.setOtp("");
        request.setNewPassword("");

        // Then
        mockMvc.perform(post("/api/password/reset-complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}