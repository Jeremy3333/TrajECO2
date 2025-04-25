package com.example.trajeco.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.UserService;
import com.example.trajeco.model.OtpRequest;
import com.example.trajeco.model.PasswordResetRequest;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/password")
public class PasswordResetController {

    @Autowired
    private UserService userService;
    
    /**
     * Endpoint to initiate the password reset process by sending an OTP to the user's email
     * @param request Contains the email to send OTP to
     * @return Success or failure response
     */
    @PostMapping("/reset-request")
    public ResponseEntity<?> requestPasswordReset(@RequestBody OtpRequest request) {
        boolean sent = userService.initiatePasswordReset(request.getEmail());
        
        if (sent) {
            return ResponseEntity.ok().body(
                    new ApiResponse(true, "Password reset OTP sent successfully to " + request.getEmail())
            );
        } else {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, "Failed to send OTP. Email may not be registered.")
            );
        }
    }
    
    /**
     * Endpoint to complete the password reset process by verifying the OTP and setting a new password
     * @param request Contains the email, OTP, and new password
     * @return Success or failure response
     */
    @PostMapping("/reset-complete")
    public ResponseEntity<?> completePasswordReset(@RequestBody PasswordResetRequest request) {
        boolean reset = userService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
        
        if (reset) {
            return ResponseEntity.ok().body(
                    new ApiResponse(true, "Password has been reset successfully")
            );
        } else {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, "Invalid or expired OTP")
            );
        }
    }
    
    /**
     * Simple response class for API responses
     */
    private static class ApiResponse {
        private final boolean success;
        private final String message;
        
        public ApiResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
}
