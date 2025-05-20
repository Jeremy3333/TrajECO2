package com.example.trajeco.Service;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.trajeco.entity.EmailOtp;
import com.example.trajeco.entity.User;
import com.example.trajeco.repository.EmailOtpRepository;
import com.example.trajeco.repository.UserRepository;
import com.mailersend.sdk.MailerSend;
import com.mailersend.sdk.emails.Email;
import com.mailersend.sdk.exceptions.MailerSendException;

@Service
public class OtpService {

    @Autowired
    private EmailOtpRepository emailOtpRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${mailersend.api.key}")
    private String mailerSendApiKey;
    
    @Value("${mailersend.from.email}")
    private String fromEmail;
    
    @Value("${mailersend.from.name}")
    private String fromName;
    
    private static final int OTP_EXPIRATION_MINUTES = 5;
    public static final int OTP_RATE_LIMIT_SECONDS = 60;
    
    // Map to track the last time an OTP was sent to a specific email
    private final Map<String, LocalDateTime> lastOtpSentTime = new HashMap<>();
    
    /**
     * Generates a 6-digit OTP, saves it to the database, and sends it via email
     * @param email The recipient's email address
     * @return true if OTP was sent successfully, false otherwise
     */
    public boolean sendOtp(String email) {
        // Check if an OTP was recently sent to this email
        if (isRateLimited(email)) {
            System.out.println("Rate limited: OTP request for " + email + " was rejected (too many requests)");
            return false;
        }
        
        // Generate a 6-digit OTP
        String otp = generateOtp();
        
        // Save OTP to database with expiration time
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES);
        EmailOtp emailOtp = new EmailOtp(email, otp, expiresAt);
        emailOtpRepository.save(emailOtp);
        
        // Update the last sent time for rate limiting
        lastOtpSentTime.put(email, LocalDateTime.now());
        
        // Send OTP via email
        return sendOtpEmail(email, otp);
    }
    
    /**
     * Checks if the email is rate limited (OTP requested too frequently)
     * @param email The email to check
     * @return true if rate limited, false otherwise
     */
    private boolean isRateLimited(String email) {
        if (!lastOtpSentTime.containsKey(email)) {
            return false;
        }
        
        LocalDateTime lastSentTime = lastOtpSentTime.get(email);
        LocalDateTime currentTime = LocalDateTime.now();
        
        // Check if the time elapsed since the last OTP was sent is less than the rate limit
        return currentTime.isBefore(lastSentTime.plusSeconds(OTP_RATE_LIMIT_SECONDS));
    }
    
    /**
     * Verifies if the provided OTP is valid for the given email
     * @param email The email associated with the OTP
     * @param otp The OTP to verify
     * @return true if OTP is valid, false otherwise
     */
    public boolean verifyOtp(String email, String otp) {
        Optional<EmailOtp> emailOtpOpt = emailOtpRepository.findByEmailAndOtp(email, otp);
        
        if (emailOtpOpt.isPresent()) {
            EmailOtp emailOtp = emailOtpOpt.get();
            
            // Check if OTP is expired
            if (LocalDateTime.now().isBefore(emailOtp.getExpiresAt())) {
                // Delete the OTP after successful verification
                emailOtpRepository.delete(emailOtp);
                
                // Mark user's email as verified
                markEmailAsVerified(email);
                
                return true;
            }
            
            // Delete expired OTP
            emailOtpRepository.delete(emailOtp);
        }
        
        return false;
    }
    
    /**
     * Marks a user's email as verified
     * @param email The email to mark as verified
     */
    private void markEmailAsVerified(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEmailVerified(true);
            userRepository.save(user);
        }
    }
    
    /**
     * Generates a random 6-digit OTP
     * @return A 6-digit OTP as a string
     */
    /**
     * Generates a cryptographically secure 6-digit OTP
     * @return A 6-digit OTP as a string
     */
    public String generateOtp() {
        try {
            SecureRandom secureRandom = SecureRandom.getInstanceStrong();
            // Generate a random number between 100000 and 999999
            int otp = 100000 + secureRandom.nextInt(900000);
            return String.valueOf(otp);
        } catch (NoSuchAlgorithmException e) {
            // Fallback to less secure random if SecureRandom.getInstanceStrong() fails
            Random fallbackRandom = new Random();
            int otp = 100000 + fallbackRandom.nextInt(900000);
            return String.valueOf(otp);
        }
    }
    
    /**
     * Sends an email with the OTP using MailerSend
     * @param email The recipient's email
     * @param otp The OTP to include in the email
     * @return true if email was sent successfully, false otherwise
     */
    private boolean sendOtpEmail(String email, String otp) {
        try {
            // Initialize MailerSend with API key
            MailerSend mailerSend = new MailerSend();
            mailerSend.setToken(mailerSendApiKey);
            
            // Create email object
            Email emailObj = new Email();
            
            // Set sender
            emailObj.setFrom(fromName, fromEmail);
            
            // Add recipient
            emailObj.addRecipient("", email);
            
            // Set subject
            emailObj.setSubject("Your TrajEco Verification Code");
            
            // Create HTML content
            String htmlContent = "<html><body>"
                    + "<h1>TrajEco Verification</h1>"
                    + "<p>Your verification code is: <strong>" + otp + "</strong></p>"
                    + "<p>This code will expire in " + OTP_EXPIRATION_MINUTES + " minutes.</p>"
                    + "<p>If you did not request this code, please ignore this email.</p>"
                    + "</body></html>";
            
            // Set HTML content
            emailObj.setHtml(htmlContent);
            
            // Set plain text content
            emailObj.setPlain("Your TrajEco verification code is: " + otp + 
                    ". This code will expire in " + OTP_EXPIRATION_MINUTES + " minutes.");
            
            // Send the email
            mailerSend.emails().send(emailObj);
            
            return true;
        } catch (MailerSendException e) {
            System.err.println("Failed to send OTP email: " + e.getMessage());
            return false;
        }
    }
}
