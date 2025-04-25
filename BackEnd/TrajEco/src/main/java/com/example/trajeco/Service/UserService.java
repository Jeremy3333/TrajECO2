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
    
    @Autowired
    private OtpService otpService;

    // Create a new user
    public User createUser(User user) {
        if (userRepository.existsById(user.getLogin())) {
            throw new IllegalArgumentException("User with this login already exists.");
        }
        // Hash the password before saving
        user.setPassword(EncryptePassword(user.getPassword()));
        // Send verification OTP to user's email
        otpService.sendOtp(user.getEmail());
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
        existingUser.setType(updatedUser.getType());
        if (updatedUser.getEmail() != null) {
            existingUser.setEmail(updatedUser.getEmail());
        }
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
        Optional<User> userOpt = userRepository.findById(login);
        
        // Check if user exists and password is correct
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(EncryptePassword(password))) {
            throw new IllegalArgumentException("Invalid login or password.");
        }
        
        User user = userOpt.get();
        
        // Check if email is verified
        if (!user.isEmailVerified()) {
            // Resend OTP to make it easier for the user to verify
            otpService.sendOtp(user.getEmail());
            throw new IllegalArgumentException("Email not verified. A new verification code has been sent to your email.");
        }
        
        return jwtTokenProvider.generateToken(user);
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
    public void logout() {
        // Implement token invalidation logic if required (e.g., maintain a blacklist)
    }
    
    /**
     * Initiates the password reset process by sending an OTP to the user's email
     * @param email The email address of the user requesting password reset
     * @return true if OTP was sent successfully, false otherwise
     */
    public boolean initiatePasswordReset(String email) {
        // Check if a user with this email exists
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        // Send OTP to the user's email
        return otpService.sendOtp(email);
    }
    
    /**
     * Resets a user's password after verifying the OTP
     * @param email The user's email
     * @param otp The OTP to verify
     * @param newPassword The new password to set
     * @return true if password was reset successfully, false otherwise
     */
    public boolean resetPassword(String email, String otp, String newPassword) {
        // Verify the OTP
        if (!otpService.verifyOtp(email, otp)) {
            return false;
        }
        
        // Find the user by email
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        // Update the password
        User user = userOpt.get();
        user.setPassword(EncryptePassword(newPassword));
        userRepository.save(user);
        
        return true;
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
