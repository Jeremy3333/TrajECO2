package com.example.trajeco.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.OtpService;
import com.example.trajeco.model.OtpRequest;
import com.example.trajeco.model.OtpVerificationRequest;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/otp")
public class OtpController {

    @Autowired
    private OtpService otpService;
    
    /**
     * Endpoint to send an OTP to the provided email
     * @param request Contains the email to send OTP to
     * @return Success or failure response
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendOtp(@RequestBody OtpRequest request) {
        boolean sent = otpService.sendOtp(request.getEmail());
        
        if (sent) {
            return ResponseEntity.ok().body(
                    new ApiResponse(true, "OTP sent successfully to " + request.getEmail())
            );
        } else {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, "Failed to send OTP. Please try again.")
            );
        }
    }
    
    /**
     * Endpoint to verify an OTP
     * @param request Contains the email and OTP to verify
     * @return Success or failure response
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest request) {
        boolean verified = otpService.verifyOtp(request.getEmail(), request.getOtp());
        
        if (verified) {
            return ResponseEntity.ok().body(
                    new ApiResponse(true, "OTP verified successfully")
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
