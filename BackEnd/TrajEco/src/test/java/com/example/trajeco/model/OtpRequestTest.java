package com.example.trajeco.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OtpRequestTest {

    private static final String TEST_EMAIL = "test@example.com";

    @Test
    public void testDefaultConstructor() {
        OtpRequest request = new OtpRequest();
        assertNull(request.getEmail());
    }

    @Test
    public void testParameterizedConstructor() {
        OtpRequest request = new OtpRequest(TEST_EMAIL);
        assertEquals(TEST_EMAIL, request.getEmail());
    }

    @Test
    public void testSetters() {
        OtpRequest request = new OtpRequest();
        request.setEmail(TEST_EMAIL);
        assertEquals(TEST_EMAIL, request.getEmail());
    }

    @Test
    public void testUpdateEmail() {
        OtpRequest request = new OtpRequest(TEST_EMAIL);
        
        // Update email
        String updatedEmail = "updated@example.com";
        request.setEmail(updatedEmail);
        
        assertEquals(updatedEmail, request.getEmail());
    }
}
