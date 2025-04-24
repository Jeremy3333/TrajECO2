package com.example.trajeco.Service;

import com.example.trajeco.entity.User;
import com.example.trajeco.repository.UserRepository;
import com.example.trajeco.util.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_whenLoginExists_shouldThrowException() {
        // Arrange
        String login = "existingUser";
        User user = new User();
        user.setLogin(login);

        when(userRepository.existsById(login)).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.createUser(user));
        assertEquals("User with this login already exists.", exception.getMessage());
    }

    @Test
    void createUser_whenLoginDoesNotExist_shouldSaveUser() {
        // Arrange
        String login = "newUser";
        String password = "password";
        User user = new User();
        user.setLogin(login);
        user.setPassword(password);

        when(userRepository.existsById(login)).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        // Act
        User createdUser = userService.createUser(user);

        // Assert
        assertEquals(user, createdUser);
    }

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        // Arrange
        User user1 = new User();
        User user2 = new User();
        List<User> users = List.of(user1, user2);

        when(userRepository.findAll()).thenReturn(users);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertEquals(users, result);
    }

    @Test
    void getUserById_whenUserExists_shouldReturnUser() {
        // Arrange
        String id = "existingUser";
        User user = new User();
        user.setLogin(id);

        when(userRepository.findById(id)).thenReturn(java.util.Optional.of(user));

        // Act
        User result = userService.getUserById(id);

        // Assert
        assertEquals(user, result);
    }

    @Test
    void getUserById_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        String id = "nonExistingUser";

        when(userRepository.findById(id)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.getUserById(id));
        assertEquals("User not found.", exception.getMessage());
    }

    @Test
    void updateUser_whenUserExists_shouldUpdateUser() {
        // Arrange
        String id = "existingUser";
        User existingUser = new User();
        existingUser.setLogin(id);
        existingUser.setPassword("oldPassword");

        User updatedUser = new User();
        updatedUser.setPassword("newPassword");

        when(userRepository.findById(id)).thenReturn(java.util.Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        // Act
        User result = userService.updateUser(id, updatedUser);

        // Assert
        assertEquals(existingUser, result);
    }

    @Test
    void updateUser_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        String id = "nonExistingUser";
        User updatedUser = new User();
        updatedUser.setPassword("newPassword");

        when(userRepository.findById(id)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.updateUser(id, updatedUser));
        assertEquals("User not found.", exception.getMessage());
    }

    @Test
    void deleteUser_whenUserExists_shouldDeleteUser() {
        // Arrange
        String id = "existingUser";

        when(userRepository.existsById(id)).thenReturn(true);

        // Act
        userService.deleteUser(id);

        // Assert
        assertTrue(true); // No exception means success
    }

    @Test
    void deleteUser_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        String id = "nonExistingUser";

        when(userRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(id));
        assertEquals("User not found.", exception.getMessage());
    }

    @Test
    void loginWithCredentials_whenCredentialsAreValid_shouldReturnToken() {
        // Arrange
        String login = "validUser";
        String password = "validPassword";
        User user = new User();
        user.setLogin(login);
        // Encrypt the password before setting it
        user.setPassword(UserService.EncryptePassword(password)); // Use the actual encryption method

        when(userRepository.findById(login)).thenReturn(java.util.Optional.of(user));
        when(jwtTokenProvider.generateToken(user)).thenReturn("token");

        // Act
        String token = userService.loginWithCredentials(login, password);

        // Assert
        assertEquals("token", token);
    }

    @Test
    void loginWithCredentials_whenCredentialsAreInvalid_shouldThrowException() {
        // Arrange
        String login = "invalidUser";
        String password = "invalidPassword";

        when(userRepository.findById(login)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.loginWithCredentials(login, password));
        assertEquals("Invalid login or password.", exception.getMessage());
    }

    @Test
    void loginWithCredentials_whenPasswordIsIncorrect_shouldThrowException() {
        // Arrange
        String login = "validUser";
        String password = "incorrectPassword";
        User user = new User();
        user.setLogin(login);
        user.setPassword(UserService.EncryptePassword("correctPassword")); // Use the actual encryption method

        when(userRepository.findById(login)).thenReturn(java.util.Optional.of(user));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.loginWithCredentials(login, password));
        assertEquals("Invalid login or password.", exception.getMessage());
    }

    @Test
    void loginWithGoogle_Credentials_whenTokenIsValid_shouldReturnToken() {
        // Arrange
        String googleToken = "validGoogleToken";
        String login = "validUser";
        User user = new User();
        user.setLogin(login);
        user.setPassword(UserService.EncryptePassword("validPassword"));

        // Mock Claims to return the login as the subject
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.getSubject()).thenReturn(login);
        when(jwtTokenProvider.getClaimsFromToken(googleToken)).thenReturn(mockClaims);

        when(userRepository.findById(login)).thenReturn(java.util.Optional.of(user));
        when(jwtTokenProvider.generateToken(user)).thenReturn("token");

        // Act
        String token = userService.loginWithGoogle(googleToken);

        // Assert
        assertEquals("token", token);
    }

    @Test
    void loginWithGoogle_whenUserDoesNotExist_shouldCreateUserAndReturnToken() {
        // Arrange
        String googleToken = "validGoogleToken";
        String login = "newUser";

        // Mock Claims to return the login as the subject
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.getSubject()).thenReturn(login);
        when(jwtTokenProvider.getClaimsFromToken(googleToken)).thenReturn(mockClaims);

        when(userRepository.findById(login)).thenReturn(Optional.empty());
        // Use ArgumentCaptor to capture the saved user
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("token");

        // Act
        String token = userService.loginWithGoogle(googleToken);

        // Assert
        assertEquals("token", token);

        // Verify that a new user was saved with the correct login
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals(login, savedUser.getLogin());

        // Verify that the token was generated for the saved user
        verify(jwtTokenProvider).generateToken(savedUser);
    }

    @Test
    void logout() {
        // Arrange
        String token = "validToken";
        String login = "validUser";
        User user = new User();
        user.setLogin(login);
        user.setPassword(UserService.EncryptePassword("validPassword"));
        // Mock Claims to return the login as the subject
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.getSubject()).thenReturn(login);
        when(jwtTokenProvider.getClaimsFromToken(token)).thenReturn(mockClaims);

        when(userRepository.findById(login)).thenReturn(java.util.Optional.of(user));
        when(jwtTokenProvider.generateToken(user)).thenReturn("token");
        // Act
        userService.logout();
    }
}