package com.example.trajeco.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.UserService;
import com.example.trajeco.entity.User;
import com.example.trajeco.model.ApiResponse;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create a new user (no authentication required)
    @PostMapping
    public ResponseEntity<ApiResponse> createUser(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.ok(new ApiResponse(true, 
                "Compte créé avec succès. Veuillez vérifier votre email pour activer votre compte.", 
                createdUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(false, "Erreur lors de la création du compte: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur interne du serveur. Veuillez réessayer plus tard."));
        }
    }

    // Get all users (requires admin authentication, handled by filters)
    @GetMapping
    public ResponseEntity<ApiResponse> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(new ApiResponse(true, "Liste des utilisateurs récupérée avec succès", users));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur lors de la récupération des utilisateurs: " + e.getMessage()));
        }
    }

    // Get user by ID (requires authentication, handled by filters)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable String id) {
        try {
            // Authentication and authorization are handled by AuthenticationFilter and AuthorizationFilter
            User user = userService.getUserById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Utilisateur récupéré avec succès", user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(false, "Utilisateur non trouvé: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur lors de la récupération de l'utilisateur: " + e.getMessage()));
        }
    }

    // Update user (requires authentication, handled by filters)
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable String id, @RequestBody User user) {
        try {
            // Authentication and authorization are handled by AuthenticationFilter and AuthorizationFilter
            User updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(new ApiResponse(true, "Profil mis à jour avec succès", updatedUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(false, "Erreur lors de la mise à jour du profil: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur interne du serveur lors de la mise à jour du profil"));
        }
    }

    // Delete user (requires authentication, handled by filters)
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable String id) {
        try {
            // Authentication and authorization are handled by AuthenticationFilter and AuthorizationFilter
            userService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse(true, "Compte supprimé avec succès"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(false, "Utilisateur non trouvé: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur lors de la suppression du compte: " + e.getMessage()));
        }
    }

    // Login with credentials
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody User loginRequest) {
        try {
            String token = userService.loginWithCredentials(loginRequest.getLogin(), loginRequest.getPassword());
            return ResponseEntity
                .ok()
                .header("Authorization", "Bearer " + token)
                .body(new ApiResponse(true, "Connexion réussie", null));
        } catch (IllegalArgumentException e) {
            // Check for specific error messages to provide better responses
            String message = e.getMessage();
            HttpStatus status = HttpStatus.UNAUTHORIZED;
            
            if (message.contains("Email not verified")) {
                return ResponseEntity
                    .status(status)
                    .body(new ApiResponse(false, "Email non vérifié. Un nouveau code de vérification a été envoyé à votre adresse email."));
            } else if (message.contains("Invalid login or password")) {
                return ResponseEntity
                    .status(status)
                    .body(new ApiResponse(false, "Identifiant ou mot de passe incorrect."));
            } else if (message.contains("rate limited")) {
                return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ApiResponse(false, "Trop de tentatives. Veuillez réessayer dans quelques minutes."));
            } else {
                return ResponseEntity
                    .status(status)
                    .body(new ApiResponse(false, "Erreur d'authentification: " + e.getMessage()));
            }
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur interne du serveur lors de la connexion"));
        }
    }

    // Login with Google
    @GetMapping("/login/google")
    public ResponseEntity<ApiResponse> loginWithGoogle(@RequestParam String googleToken) {
        try {
            String token = userService.loginWithGoogle(googleToken);
            return ResponseEntity
                .ok()
                .header("Authorization", "Bearer " + token)
                .body(new ApiResponse(true, "Connexion avec Google réussie", token));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse(false, "Erreur lors de la connexion avec Google: " + e.getMessage()));
        }
    }

    // Logout
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout() {
        try {
            userService.logout();
            return ResponseEntity.ok(new ApiResponse(true, "Déconnexion réussie"));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Erreur lors de la déconnexion: " + e.getMessage()));
        }
    }
    
    // Global exception handler for this controller
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleException(Exception e) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ApiResponse(false, "Erreur inattendue: " + e.getMessage()));
    }
}