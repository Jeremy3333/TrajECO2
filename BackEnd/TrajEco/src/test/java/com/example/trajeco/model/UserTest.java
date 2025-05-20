package com.example.trajeco.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import com.example.trajeco.entity.User.UserType;

public class UserTest {

    private static final String TEST_LOGIN = "testuser";
    private static final String TEST_PASSWORD = "password123";

    @Test
    public void testDefaultConstructor() {
        User user = new User();
        assertNull(user.getLogin());
        assertNull(user.getPassword());
        assertNull(user.getType());
    }

    @Test
    public void testParameterizedConstructor() {
        User user = new User(TEST_LOGIN, TEST_PASSWORD, UserType.NORMAL);
        assertEquals(TEST_LOGIN, user.getLogin());
        assertEquals(TEST_PASSWORD, user.getPassword());
        assertEquals(UserType.NORMAL, user.getType());
    }

    @Test
    public void testSetters() {
        User user = new User();
        user.setLogin(TEST_LOGIN);
        user.setPassword(TEST_PASSWORD);
        user.setType(UserType.ADMIN);
        
        assertEquals(TEST_LOGIN, user.getLogin());
        assertEquals(TEST_PASSWORD, user.getPassword());
        assertEquals(UserType.ADMIN, user.getType());
    }

    @Test
    public void testUpdateFields() {
        User user = new User(TEST_LOGIN, TEST_PASSWORD, UserType.NORMAL);
        
        // Update fields
        String updatedLogin = "updateduser";
        String updatedPassword = "updatedPassword123";
        
        user.setLogin(updatedLogin);
        user.setPassword(updatedPassword);
        user.setType(UserType.ADMIN);
        
        assertEquals(updatedLogin, user.getLogin());
        assertEquals(updatedPassword, user.getPassword());
        assertEquals(UserType.ADMIN, user.getType());
    }
}
