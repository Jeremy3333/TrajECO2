package com.example.trajeco.controller;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.trajeco.Service.UserService;
import com.example.trajeco.entity.User;
import com.example.trajeco.entity.User.UserType;
import com.example.trajeco.util.JwtTokenProvider;

class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private String validToken = "valid.token.here";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        
        // Create a test user with email verified
        testUser = new User();
        testUser.setLogin("validuser@example.com");
        testUser.setPassword("password123");
        testUser.setType(UserType.NORMAL);
        testUser.setEmailVerified(true);
    }

    @Test
    void loginAndGetToken_Success() throws Exception {
        // Setup test user
        when(userService.loginWithCredentials("validuser@example.com", "password123"))
            .thenReturn(validToken);
        
        // Perform login and extract token
        String response = mockMvc.perform(post("/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"validuser@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Authorization"))
                .andReturn().getResponse().getHeader("Authorization");
        
        // Update validToken with the actual token from response
        if (response != null && response.startsWith("Bearer ")) {
            validToken = response.substring(7); // Remove "Bearer " prefix
        }
        
        // Verify the token was set
        assert validToken != null && !validToken.isEmpty() : "Failed to get valid token";
    }

    // Other test methods remain the same, but now they'll use the updated validToken
    @Test
    void createUser_Success() throws Exception {
        when(userService.createUser(any(User.class))).thenReturn(testUser);
        
        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Compte créé avec succès. Veuillez vérifier votre email pour activer votre compte."));
    }

    @Test
    void getAllUsers_Admin_Success() throws Exception {
        // First login to get a valid token
        loginAndGetToken_Success();
        
        List<User> users = Arrays.asList(testUser);
        when(userService.getAllUsers()).thenReturn(users);
        
        mockMvc.perform(get("/users")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getUserById_Success() throws Exception {
        // First login to get a valid token
        loginAndGetToken_Success();
        
        when(userService.getUserById("1")).thenReturn(testUser);
        
        mockMvc.perform(get("/users/1")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.login").value("validuser@example.com"));
    }

    @Test
    void updateUser_Success() throws Exception {
        when(userService.updateUser(anyString(), any(User.class))).thenReturn(testUser);
        
        mockMvc.perform(put("/users/1")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"updated@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void deleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser("1");
        
        mockMvc.perform(delete("/users/1")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void login_Success() throws Exception {
        when(userService.loginWithCredentials(anyString(), anyString()))
            .thenReturn(validToken);
        
        mockMvc.perform(post("/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Authorization", "Bearer " + validToken))
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void loginWithGoogle_Success() throws Exception {
        when(userService.loginWithGoogle(anyString())).thenReturn(validToken);
        
        mockMvc.perform(get("/users/login/google")
                .param("googleToken", "google-oauth-token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Authorization", "Bearer " + validToken))
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void logout_Success() throws Exception {
        doNothing().when(userService).logout();
        
        mockMvc.perform(post("/users/logout")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void createUser_InvalidData_ReturnsBadRequest() throws Exception {
        when(userService.createUser(any(User.class)))
                .thenThrow(new IllegalArgumentException("Email already exists"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"invalid@example.com\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la création du compte: Email already exists"));
    }

    @Test
    void createUser_InternalError_Returns500() throws Exception {
        when(userService.createUser(any(User.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur interne du serveur. Veuillez réessayer plus tard."));
    }

    @Test
    void getAllUsers_InternalError_Returns500() throws Exception {
        loginAndGetToken_Success(); // Ensure valid token
        when(userService.getAllUsers()).thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la récupération des utilisateurs: Database error"));
    }

    @Test
    void getUserById_NotFound_Returns404() throws Exception {
        loginAndGetToken_Success();
        when(userService.getUserById("nonexistent"))
                .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(get("/users/nonexistent")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Utilisateur non trouvé: User not found"));
    }

    @Test
    void updateUser_NotFound_Returns400() throws Exception {
        loginAndGetToken_Success();
        when(userService.updateUser(anyString(), any(User.class)))
                .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(put("/users/nonexistent")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"updated@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la mise à jour du profil: User not found"));
    }

    @Test
    void deleteUser_NotFound_Returns404() throws Exception {
        loginAndGetToken_Success();
        doThrow(new IllegalArgumentException("User not found")).when(userService).deleteUser("nonexistent");

        mockMvc.perform(delete("/users/nonexistent")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Utilisateur non trouvé: User not found"));
    }

    @Test
    void login_EmailNotVerified_Returns401WithMessage() throws Exception {
        when(userService.loginWithCredentials(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Email not verified"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"unverified@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email non vérifié. Un nouveau code de vérification a été envoyé à votre adresse email."));
    }

    @Test
    void login_InvalidCredentials_Returns401() throws Exception {
        when(userService.loginWithCredentials(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid login or password"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"wrong@example.com\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Identifiant ou mot de passe incorrect."));
    }

    @Test
    void login_RateLimited_Returns429() throws Exception {
        when(userService.loginWithCredentials(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Too many attempts, rate limited"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Trop de tentatives. Veuillez réessayer dans quelques minutes."));
    }

    @Test
    void loginWithGoogle_InvalidToken_Returns401() throws Exception {
        when(userService.loginWithGoogle(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid Google token"));

        mockMvc.perform(get("/users/login/google")
                        .param("googleToken", "invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la connexion avec Google: Invalid Google token"));
    }

    @Test
    void logout_InternalError_Returns500() throws Exception {
        loginAndGetToken_Success();
        doThrow(new RuntimeException("Logout failed")).when(userService).logout();

        mockMvc.perform(post("/users/logout")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la déconnexion: Logout failed"));
    }

    @Test
    void handleException_Returns500() throws Exception {
        when(userService.getAllUsers()).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void updateUser_InternalError_Returns500() throws Exception {
        loginAndGetToken_Success();
        when(userService.updateUser(anyString(), any(User.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/users/1")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"updated@example.com\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur interne du serveur lors de la mise à jour du profil"));
    }

    @Test
    void getUserById_InternalError_Returns500() throws Exception {
        loginAndGetToken_Success();
        when(userService.getUserById("1"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/users/1")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la récupération de l'utilisateur: Database error"));
    }

    @Test
    void deleteUser_InternalError_Returns500() throws Exception {
        loginAndGetToken_Success();
        doThrow(new RuntimeException("Database error")).when(userService).deleteUser("1");

        mockMvc.perform(delete("/users/1")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la suppression du compte: Database error"));
    }

    @Test
    void login_InternalError_Returns500() throws Exception {
        when(userService.loginWithCredentials(anyString(), anyString()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur interne du serveur lors de la connexion"));
    }

    @Test
    void loginWithGoogle_InternalError_Returns401() throws Exception {
        when(userService.loginWithGoogle(anyString()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/users/login/google")
                        .param("googleToken", "google-oauth-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erreur lors de la connexion avec Google: Database error"));
    }
}
