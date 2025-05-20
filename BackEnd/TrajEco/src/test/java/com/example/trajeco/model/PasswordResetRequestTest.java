package com.example.trajeco.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

public class PasswordResetRequestTest {

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_OTP = "123456";
    private static final String TEST_PASSWORD = "newPassword123";

    @Test
    public void testDefaultConstructor() {
        PasswordResetRequest request = new PasswordResetRequest();
        assertNull(request.getEmail());
        assertNull(request.getOtp());
        assertNull(request.getNewPassword());
    }

    @Test
    public void testParameterizedConstructor() {
        PasswordResetRequest request = new PasswordResetRequest(TEST_EMAIL, TEST_OTP, TEST_PASSWORD);
        assertEquals(TEST_EMAIL, request.getEmail());
        assertEquals(TEST_OTP, request.getOtp());
        assertEquals(TEST_PASSWORD, request.getNewPassword());
    }

    @Test
    public void testSetters() {
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail(TEST_EMAIL);
        request.setOtp(TEST_OTP);
        request.setNewPassword(TEST_PASSWORD);
        
        assertEquals(TEST_EMAIL, request.getEmail());
        assertEquals(TEST_OTP, request.getOtp());
        assertEquals(TEST_PASSWORD, request.getNewPassword());
    }

    @Test
    public void testUpdateFields() {
        PasswordResetRequest request = new PasswordResetRequest(TEST_EMAIL, TEST_OTP, TEST_PASSWORD);
        
        // Update fields
        String updatedEmail = "updated@example.com";
        String updatedOtp = "654321";
        String updatedPassword = "updatedPassword123";
        
        request.setEmail(updatedEmail);
        request.setOtp(updatedOtp);
        request.setNewPassword(updatedPassword);
        
        assertEquals(updatedEmail, request.getEmail());
        assertEquals(updatedOtp, request.getOtp());
        assertEquals(updatedPassword, request.getNewPassword());
    }
}
