package com.example.trajeco.controller;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
}
