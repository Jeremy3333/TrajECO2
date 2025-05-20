package com.example.trajeco.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.example.trajeco.entity.User;
import com.example.trajeco.repository.UserRepository;
import com.example.trajeco.util.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLogin("testuser");
        testUser.setPassword(userService.EncryptePassword("password"));
        testUser.setType(User.UserType.NORMAL);
        testUser.setEmail("test@example.com"); // Ensure email is set
        testUser.setEmailVerified(false); // Explicitly mark email as unverified
    }

    @Test
    void createUser_Success() {
        // Setup test user with password and email
        User newUser = new User();
        newUser.setLogin("newuser");
        newUser.setPassword("validPassword");
        newUser.setEmail("user@example.com"); // Add email to avoid null

        // Mock repository responses
        when(userRepository.existsById("newuser")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // Execute
        User createdUser = userService.createUser(newUser);

        // Verify
        assertNotNull(createdUser);
        assertEquals("newuser", createdUser.getLogin());
        verify(otpService).sendOtp("user@example.com"); // Verify email matches
    }

    @Test
    void createUser_DuplicateLogin() {
        when(userRepository.existsById("existinguser")).thenReturn(true);

        User duplicateUser = new User();
        duplicateUser.setLogin("existinguser");

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(duplicateUser));
    }

    @Test
    void getAllUsers_Success() {
        when(userRepository.findAll()).thenReturn(Collections.singletonList(testUser));

        List<User> users = userService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals("testuser", users.get(0).getLogin());
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));

        User foundUser = userService.getUserById("testuser");

        assertEquals("testuser", foundUser.getLogin());
    }

    @Test
    void getUserById_NotFound() {
        when(userRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.getUserById("unknown"));
    }

    @Test
    void updateUser_Success() {
        User updatedUser = new User();
        updatedUser.setType(User.UserType.ADMIN);
        updatedUser.setEmail("new@example.com");

        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.updateUser("testuser", updatedUser);

        assertEquals(User.UserType.ADMIN, result.getType());
        assertEquals("new@example.com", result.getEmail());
    }

    @Test
    void deleteUser_Success() {
        when(userRepository.existsById("testuser")).thenReturn(true);
        doNothing().when(userRepository).deleteById("testuser");

        userService.deleteUser("testuser");
        verify(userRepository).deleteById("testuser");
    }

    @Test
    void deleteUser_NotFound() {
        when(userRepository.existsById("unknown")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser("unknown"));
    }

    @Test
    void loginWithCredentials_Success() {
        User testUser = new User();
        testUser.setLogin("testuser");
        testUser.setPassword(userService.EncryptePassword("password")); // Use encrypted password
        testUser.setEmailVerified(true);

        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("jwt-token");

        String token = userService.loginWithCredentials("testuser", "password");

        assertNotNull(token);
        assertEquals("jwt-token", token);
    }

    @Test
    void loginWithCredentials_InvalidPassword() {
        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(IllegalArgumentException.class,
                () -> userService.loginWithCredentials("testuser", "wrongpass"));
    }

    @Test
    void loginWithCredentials_UnverifiedEmail() {
        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.loginWithCredentials("testuser", "password"));

        assertEquals("Email not verified. A new verification code has been sent to your email.", exception.getMessage());
        verify(otpService).sendOtp("test@example.com"); // Now this should pass
    }

    @Test
    void initiatePasswordReset_Success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(otpService.sendOtp("test@example.com")).thenReturn(true);

        boolean result = userService.initiatePasswordReset("test@example.com");

        assertTrue(result);
    }

    @Test
    void resetPassword_Success() {
        when(otpService.verifyOtp("test@example.com", "123456")).thenReturn(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        boolean result = userService.resetPassword("test@example.com", "123456", "newpassword");

        assertTrue(result);
        assertNotEquals("password", testUser.getPassword());
    }

    @Test
    void passwordEncryption_Valid() {
        String encrypted = userService.EncryptePassword("password");

        assertNotNull(encrypted);
        assertEquals(64, encrypted.length());
        assertTrue(encrypted.matches("^[a-f0-9]{64}$"));
    }

    @Test
    void updateUser_EmailNotUpdatedWhenNull() {
        // Create an updated user with null email
        User updatedUser = new User();
        updatedUser.setType(User.UserType.ADMIN); // Change type but leave email null

        when(userRepository.findById("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.updateUser("testuser", updatedUser);

        // Verify type is updated but email remains unchanged
        assertEquals(User.UserType.ADMIN, result.getType());
        assertEquals("test@example.com", result.getEmail()); // Original email remains
        verify(userRepository).save(testUser);
    }

    @Test
    void loginWithCredentials_UserNotFound() {
        when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.loginWithCredentials("nonexistent", "anypassword"));

        assertEquals("Invalid login or password.", exception.getMessage());
        verify(otpService, never()).sendOtp(anyString());
    }

    @Test
    void loginWithCredentials_GoogleUserEmptyPassword() {
        User googleUser = new User();
        googleUser.setLogin("googleuser@example.com");
        googleUser.setPassword(""); // Password empty as per Google login
        googleUser.setEmailVerified(true);

        when(userRepository.findById("googleuser@example.com")).thenReturn(Optional.of(googleUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.loginWithCredentials("googleuser@example.com", "anypassword"));

        assertEquals("Invalid login or password.", exception.getMessage());
    }

    @Test
    void loginWithCredentials_JwtGenerationFailure() {
        User verifiedUser = new User();
        verifiedUser.setLogin("verifieduser");
        verifiedUser.setPassword(userService.EncryptePassword("password"));
        verifiedUser.setEmailVerified(true);

        when(userRepository.findById("verifieduser")).thenReturn(Optional.of(verifiedUser));
        when(jwtTokenProvider.generateToken(verifiedUser)).thenThrow(new RuntimeException("JWT generation failed"));

        assertThrows(RuntimeException.class,
                () -> userService.loginWithCredentials("verifieduser", "password"));
    }

    @Test
    void loginWithGoogle_ExistingUser_ReturnsToken() {
        // Setup
        String googleToken = "valid-google-token";
        String email = "existing@example.com";
        User existingUser = new User();
        existingUser.setLogin(email);
        existingUser.setType(User.UserType.ADMIN);

        // Mock JwtTokenProvider to return claims with email as subject
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(email);
        when(jwtTokenProvider.getClaimsFromToken(googleToken)).thenReturn(claims);

        // Mock repository to return existing user
        when(userRepository.findById(email)).thenReturn(Optional.of(existingUser));
        when(jwtTokenProvider.generateToken(existingUser)).thenReturn("generated-token");

        // Execute
        String token = userService.loginWithGoogle(googleToken);

        // Verify
        assertEquals("generated-token", token);
        verify(userRepository, never()).save(any()); // Existing user is not saved again
    }

    @Test
    void loginWithGoogle_NewUser_CreatesUserAndReturnsToken() {
        String googleToken = "valid-google-token";
        String email = "newuser@example.com";

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(email);
        when(jwtTokenProvider.getClaimsFromToken(googleToken)).thenReturn(claims);

        when(userRepository.findById(email)).thenReturn(Optional.empty());

        User newUser = new User();
        newUser.setLogin(email);
        newUser.setPassword("");
        newUser.setType(User.UserType.NORMAL);
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(jwtTokenProvider.generateToken(newUser)).thenReturn("new-token");

        String token = userService.loginWithGoogle(googleToken);

        assertEquals("new-token", token);
        verify(userRepository).save(argThat(u ->
                u.getLogin().equals(email) &&
                        u.getPassword().isEmpty() &&
                        u.getType() == User.UserType.NORMAL
        )); // Verify new user is created correctly
    }

    @Test
    void loginWithGoogle_InvalidToken_ThrowsException() {
        String invalidToken = "invalid-token";
        when(jwtTokenProvider.getClaimsFromToken(invalidToken)).thenThrow(new RuntimeException("Invalid token"));

        assertThrows(RuntimeException.class, () -> userService.loginWithGoogle(invalidToken));
    }

    @Test
    void loginWithGoogle_TokenGeneratedForCorrectUser() {
        String googleToken = "token";
        String email = "user@example.com";
        User user = new User();
        user.setLogin(email);

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(email);
        when(jwtTokenProvider.getClaimsFromToken(googleToken)).thenReturn(claims);
        when(userRepository.findById(email)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken(user)).thenReturn("correct-token");

        String resultToken = userService.loginWithGoogle(googleToken);

        assertEquals("correct-token", resultToken);
        verify(jwtTokenProvider).generateToken(user); // Ensure token is generated for the correct user
    }

    @Test
    void initiatePasswordReset_UserNotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        boolean result = userService.initiatePasswordReset("nonexistent@example.com");

        assertFalse(result);
        verify(otpService, never()).sendOtp(anyString());
    }

    @Test
    void resetPassword_InvalidOtp() {
        when(otpService.verifyOtp("test@example.com", "wrong-otp")).thenReturn(false);

        boolean result = userService.resetPassword("test@example.com", "wrong-otp", "newpassword");

        assertFalse(result);
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPassword_UserNotFound() {
        when(otpService.verifyOtp("nonexistent@example.com", "123456")).thenReturn(true);
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        boolean result = userService.resetPassword("nonexistent@example.com", "123456", "newpassword");

        assertFalse(result);
        verify(userRepository, never()).save(any());
    }
}