package com.example.trajeco.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.trajeco.entity.User;
import com.example.trajeco.repository.UserRepository;
import com.example.trajeco.util.JwtTokenProvider;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    

    // Create a new user
    public User createUser(User user) {
        if (userRepository.existsById(user.getLogin())) {
            throw new IllegalArgumentException("User with this login already exists.");
        }
        // Hash the password before saving
        user.setPassword(EncryptePassword(user.getPassword()));
        return userRepository.save(user);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    // Update user
    public User updateUser(String id, User updatedUser) {
        User existingUser = getUserById(id);
        // Hash the password before updating
        existingUser.setPassword(EncryptePassword(updatedUser.getPassword()));
        existingUser.setType(updatedUser.getType());
        return userRepository.save(existingUser);
    }

    // Delete user
    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found.");
        }
        userRepository.deleteById(id);
    }

    // Login with credentials
    public String loginWithCredentials(String login, String password) {
        Optional<User> user = userRepository.findById(login);
        if (user.isEmpty() || !user.get().getPassword().equals(EncryptePassword(password))) {
            throw new IllegalArgumentException("Invalid login or password.");
        }
        user.get().setLoggedIn(true); // Set user as logged in
        userRepository.save(user.get()); // Save the updated user status
        return "Bearer " + jwtTokenProvider.generateToken(user.get());
    }

    // Login with Google
    public String loginWithGoogle(String googleToken) {
        // Validate the Google token and extract user information
        System.out.println("Google token: " + googleToken);
        String email = jwtTokenProvider.getClaimsFromToken(googleToken).getSubject();
        System.out.println("Google token email: " + email);
        // Check if the user exists in the database
        User user = userRepository.findById(email).orElseGet(() -> {
            // Create a new user if not found
            User newUser = new User();
            newUser.setLogin(email);
            newUser.setPassword(""); // No password for Google users
            newUser.setType(User.UserType.NORMAL);
            return userRepository.save(newUser);
        });

        // Generate a JWT for the user
        return jwtTokenProvider.generateToken(user);
    }

    // Logout (optional, depending on token invalidation strategy)
    public void logout(String token) {
        // Implement token invalidation logic if required (e.g., maintain a blacklist)
        // get the user from the token and set isLoggedIn to false
        //remove the bearer from the token
        
        token = token.substring(7);
        String userLogin = jwtTokenProvider.getLoginFromToken(token);
        User user = userRepository.findById(userLogin).orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setLoggedIn(false);
        userRepository.save(user);
    }

    private String EncryptePassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("Error encrypting password", e);
        }
    }
}