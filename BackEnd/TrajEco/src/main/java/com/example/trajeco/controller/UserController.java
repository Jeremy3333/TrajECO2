package com.example.trajeco.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.UserService;
import com.example.trajeco.entity.User;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create a new user (no authentication required)
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        System.out.println("Creating user: " + user);
        User createdUser = userService.createUser(user);
        return ResponseEntity.ok(createdUser);
    }

    // Get all users (requires admin authentication, handled by filters)
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // Get user by ID (requires authentication, handled by filters)
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id, @RequestAttribute("user") String authenticatedUserId) {
        // Ensure the authenticated user can only access their own data
        if (!id.equals(authenticatedUserId)) {
            return ResponseEntity.status(403).body(null);
        }
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // Update user (requires authentication, handled by filters)
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User user, @RequestAttribute("user") String authenticatedUserId) {
        // Ensure the authenticated user can only update their own data
        if (!id.equals(authenticatedUserId)) {
            return ResponseEntity.status(403).body(null);
        }
        User updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(updatedUser);
    }

    // Delete user (requires authentication, handled by filters)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id, @RequestAttribute("user") String authenticatedUserId) {
        // Ensure the authenticated user can only delete their own data
        if (!id.equals(authenticatedUserId)) {
            return ResponseEntity.status(403).build();
        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Login with credentials
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        String token = userService.loginWithCredentials(loginRequest.getLogin(), loginRequest.getPassword());
        //get the token into the response header 
        ResponseEntity<String> response = ResponseEntity.ok().header("Authorization", token).body("Login successful");
        // Set the token in the response header
        return response;
    }

    // Login with Google
    @GetMapping("/login/google")
    public ResponseEntity<?> loginWithGoogle(@RequestParam String googleToken) {
        String token = userService.loginWithGoogle(googleToken);
        return ResponseEntity.ok().body(token);
    }

    // Logout
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String token) {
        userService.logout(token);
        return ResponseEntity.noContent().build();
    }
}