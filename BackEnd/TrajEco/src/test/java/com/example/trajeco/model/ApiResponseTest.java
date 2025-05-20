package com.example.trajeco.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Test class for ApiResponse model
 */
public class ApiResponseTest {

    @Test
    public void testApiResponseWithData() {
        // Arrange
        boolean success = true;
        String message = "Success message";
        String data = "Test data";
        
        // Act
        ApiResponse response = new ApiResponse(success, message, data);
        
        // Assert
        assertTrue(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }
    
    @Test
    public void testApiResponseWithoutData() {
        // Arrange
        boolean success = false;
        String message = "Error message";
        
        // Act
        ApiResponse response = new ApiResponse(success, message);
        
        // Assert
        assertFalse(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertNull(response.getData());
    }
    
    @Test
    public void testApiResponseWithNullMessage() {
        // Arrange
        boolean success = true;
        String message = null;
        Object data = new Object();
        
        // Act
        ApiResponse response = new ApiResponse(success, message, data);
        
        // Assert
        assertTrue(response.isSuccess());
        assertNull(response.getMessage());
        assertNotNull(response.getData());
    }
}
