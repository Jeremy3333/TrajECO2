package com.example.trajeco.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;

@ExtendWith(MockitoExtension.class)
class AddedDataTest {

    private AddedData addedData;
    private User testUser;
    private final String testJsonData = "{\"key\":\"value\"}";
    private final Long testId = 1L;

    @BeforeEach
    void setUp() {
        // Initialize test user
        testUser = new User();
        testUser.setLogin("testuser");
        
        // Initialize AddedData with test data
        addedData = new AddedData();
        addedData.setId(testId);
        addedData.setUser(testUser);
        addedData.setJsonData(testJsonData);
    }

    @Test
    void testGettersAndSetters() {
        // Test getters with values set in setUp
        assertEquals(testId, addedData.getId());
        assertEquals(testUser, addedData.getUser());
        assertEquals(testJsonData, addedData.getJsonData());

        // Test setters with new values
        Long newId = 2L;
        User newUser = new User();
        newUser.setLogin("newuser");
        String newJsonData = "{\"newKey\":\"newValue\"}";

        addedData.setId(newId);
        addedData.setUser(newUser);
        addedData.setJsonData(newJsonData);

        assertEquals(newId, addedData.getId());
        assertEquals(newUser, addedData.getUser());
        assertEquals(newJsonData, addedData.getJsonData());
    }

    @Test
    void testUserRelationship() {
        // Test the bidirectional relationship
        assertNotNull(addedData.getUser());
        assertEquals("testuser", addedData.getUser().getLogin());

        // Test setting user to null
        addedData.setUser(null);
        assertNull(addedData.getUser());
    }

    @Test
    void testJsonDataHandling() {
        // Test with null JSON data
        addedData.setJsonData(null);
        assertNull(addedData.getJsonData());

        // Test with empty string
        addedData.setJsonData("");
        assertEquals("", addedData.getJsonData());

        // Test with large JSON data
        String largeJson = "{\"largeData\":\"" + "x".repeat(10000) + "\"}";
        addedData.setJsonData(largeJson);
        assertEquals(largeJson, addedData.getJsonData());
    }

    @Test
    void testEqualsAndHashCode() {
        // Create another instance with the same state
        AddedData sameAddedData = new AddedData();
        sameAddedData.setId(testId);
        sameAddedData.setUser(testUser);
        sameAddedData.setJsonData(testJsonData);

        // Create another instance with different ID
        AddedData differentAddedData = new AddedData();
        differentAddedData.setId(999L);
        differentAddedData.setUser(testUser);
        differentAddedData.setJsonData(testJsonData);

        // Test equals
        assertEquals(addedData, sameAddedData, "Objects with same state should be equal");
        assertNotEquals(addedData, differentAddedData, "Objects with different IDs should not be equal");
        assertNotEquals(addedData, null, "Object should not be equal to null");
        assertNotEquals(addedData, new Object(), "Object should not be equal to different type");

        // Test hashCode
        assertEquals(addedData.hashCode(), sameAddedData.hashCode(), 
            "Equal objects must have the same hash code");
        // Note: Different objects can have the same hash code, so we don't test for inequality
    }

    @Test
    void testToString() {
        String toString = addedData.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("id=" + testId));
        assertTrue(toString.contains("user=" + testUser));
        // JSON data might be truncated in toString, so we just check if it's included
        assertTrue(toString.contains("jsonData="));
    }

    @Test
    void testLobAnnotation() throws NoSuchFieldException {
        // Verify that jsonData field has @Lob annotation
        assertNotNull(AddedData.class.getDeclaredField("jsonData").getAnnotation(Lob.class));
    }

    @Test
    void testManyToOneRelationship() throws NoSuchFieldException {
        // Verify the ManyToOne relationship with User
        assertNotNull(AddedData.class.getDeclaredField("user").getAnnotation(ManyToOne.class));
        
        // Verify JoinColumn annotation
        JoinColumn joinColumn = AddedData.class.getDeclaredField("user")
                .getAnnotation(JoinColumn.class);
        assertNotNull(joinColumn);
        assertEquals("user_login", joinColumn.name());
        assertFalse(joinColumn.nullable());
    }
}
