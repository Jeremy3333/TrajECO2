package com.example.trajeco.util;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.trajeco.entity.User;

@ExtendWith(MockitoExtension.class)
public class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    private User testUser;
    private Map<String, Object> testClaims;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLogin("testuser");
        testUser.setType(User.UserType.NORMAL);

        testClaims = new HashMap<>();
        testClaims.put("login", "testuser");
        testClaims.put("type", "SIMPLE");
        
        // Set a very long expiration time for testing
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 1000 * 60 * 60 * 24); // 24 hours
    }

    @Test
    void testGenerateToken_User() {
        String token = jwtTokenProvider.generateToken(testUser);
        assertNotNull(token);
        assertTrue(token.startsWith("eyJ")); // JWT starts with eyJ
    }

    @Test
    void testGenerateToken_Claims() {
        String token = jwtTokenProvider.generateToken(testClaims);
        assertNotNull(token);
        assertTrue(token.startsWith("eyJ"));
    }

    @Test
    void testGetLoginFromToken() {
        String token = jwtTokenProvider.generateToken(testClaims);
        String login = jwtTokenProvider.getLoginFromToken(token);
        assertEquals("testuser", login);
    }

    @Test
    void testGetTypeFromToken() {
        String token = jwtTokenProvider.generateToken(testClaims);
        String type = jwtTokenProvider.getTypeFromToken(token);
        assertEquals("SIMPLE", type);
    }

    @Test
    void testGetClaimsFromToken() {
        String token = jwtTokenProvider.generateToken(testClaims);
        Map<String, Object> claims = jwtTokenProvider.getClaimsFromToken(token);
        assertNotNull(claims);
        assertEquals("testuser", claims.get("login"));
        assertEquals("SIMPLE", claims.get("type"));
    }

    @Test
    void testTokenExpiration() {
        // Set expiration to 1 second
        Object originalExpirationObj = ReflectionTestUtils.getField(jwtTokenProvider, "jwtExpirationMs");
        int originalExpiration = originalExpirationObj instanceof Integer ? 
            (Integer) originalExpirationObj : 
            ((Long) originalExpirationObj).intValue();
        
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 1000);
        
        String token = jwtTokenProvider.generateToken(testClaims);
        
        // Wait for 2 seconds
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThrows(Exception.class, () -> {
            jwtTokenProvider.getClaimsFromToken(token);
        });
        
        // Restore original expiration time
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", originalExpiration);
    }

    @Test
    void testGetEmailFromGoogleToken() {
        String email = jwtTokenProvider.GetEmailFromGoogleToken("any_token");
        assertEquals("email", email);
    }
}
