package com.example.trajeco.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OtpVerificationRequestTest {

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_OTP = "123456";

    @Test
    public void testDefaultConstructor() {
        OtpVerificationRequest request = new OtpVerificationRequest();
        assertNull(request.getEmail());
        assertNull(request.getOtp());
    }

    @Test
    public void testParameterizedConstructor() {
        OtpVerificationRequest request = new OtpVerificationRequest(TEST_EMAIL, TEST_OTP);
        assertEquals(TEST_EMAIL, request.getEmail());
        assertEquals(TEST_OTP, request.getOtp());
    }

    @Test
    public void testSetters() {
        OtpVerificationRequest request = new OtpVerificationRequest();
        request.setEmail(TEST_EMAIL);
        request.setOtp(TEST_OTP);
        
        assertEquals(TEST_EMAIL, request.getEmail());
        assertEquals(TEST_OTP, request.getOtp());
    }

    @Test
    public void testUpdateFields() {
        OtpVerificationRequest request = new OtpVerificationRequest(TEST_EMAIL, TEST_OTP);
        
        // Update fields
        String updatedEmail = "updated@example.com";
        String updatedOtp = "654321";
        
        request.setEmail(updatedEmail);
        request.setOtp(updatedOtp);
        
        assertEquals(updatedEmail, request.getEmail());
        assertEquals(updatedOtp, request.getOtp());
    }
}
