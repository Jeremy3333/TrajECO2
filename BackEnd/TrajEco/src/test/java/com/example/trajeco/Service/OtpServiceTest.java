package com.example.trajeco.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.example.trajeco.Service.OtpService;
import com.example.trajeco.entity.EmailOtp;
import com.example.trajeco.entity.User;
import com.example.trajeco.repository.EmailOtpRepository;
import com.example.trajeco.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class OtpServiceTest {

    @Mock
    private EmailOtpRepository emailOtpRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OtpService otpService;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this).close();

        // Reset the lastOtpSentTime map before each test
        Field lastOtpSentTimeField = OtpService.class.getDeclaredField("lastOtpSentTime");
        lastOtpSentTimeField.setAccessible(true);
        Map<String, LocalDateTime> lastOtpSentTime = new HashMap<>();
        lastOtpSentTimeField.set(otpService, lastOtpSentTime);
    }

    @Test
    void verifyOtp_ValidAndNotExpired_ReturnsTrueAndDeletesOtp() {
        String email = "test@example.com";
        String otp = "123456";
        EmailOtp emailOtp = new EmailOtp(email, otp, LocalDateTime.now().plusMinutes(5));
        User user = new User();
        user.setEmail(email);
        user.setEmailVerified(false);

        when(emailOtpRepository.findByEmailAndOtp(email, otp)).thenReturn(Optional.of(emailOtp));
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        assertTrue(otpService.verifyOtp(email, otp));
        verify(emailOtpRepository).delete(emailOtp);
        verify(userRepository).save(user);
        assertTrue(user.isEmailVerified());
    }

    @Test
    void verifyOtp_ValidButExpired_ReturnsFalseAndDeletesOtp() {
        String email = "test@example.com";
        String otp = "123456";
        EmailOtp emailOtp = new EmailOtp(email, otp, LocalDateTime.now().minusMinutes(1));

        when(emailOtpRepository.findByEmailAndOtp(email, otp)).thenReturn(Optional.of(emailOtp));

        assertFalse(otpService.verifyOtp(email, otp));
        verify(emailOtpRepository).delete(emailOtp);
        verify(userRepository, never()).save(any());
    }

    @Test
    void verifyOtp_InvalidOtp_ReturnsFalse() {
        String email = "test@example.com";
        String otp = "wrong";

        when(emailOtpRepository.findByEmailAndOtp(email, otp)).thenReturn(Optional.empty());

        assertFalse(otpService.verifyOtp(email, otp));
        verify(emailOtpRepository, never()).delete(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void verifyOtp_UserNotExists_NoActionTaken() {
        String email = "nonexistent@example.com";
        String otp = "123456";
        EmailOtp emailOtp = new EmailOtp(email, otp, LocalDateTime.now().plusMinutes(5));

        when(emailOtpRepository.findByEmailAndOtp(email, otp)).thenReturn(Optional.of(emailOtp));
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertTrue(otpService.verifyOtp(email, otp));
        verify(emailOtpRepository).delete(emailOtp);
        verify(userRepository, never()).save(any());
    }

    @Test
    void generateOtp_ReturnsSixDigits() {
        String otp = otpService.generateOtp();
        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertTrue(otp.matches("\\d{6}"));
    }

    @Test
    void isRateLimited_NoPreviousRequest_ReturnsFalse() throws Exception {
        Method isRateLimited = OtpService.class.getDeclaredMethod("isRateLimited", String.class);
        isRateLimited.setAccessible(true);
        assertFalse((boolean) isRateLimited.invoke(otpService, "test@example.com"));
    }

    @Test
    void isRateLimited_WithinLimit_ReturnsTrue() throws Exception {
        String email = "test@example.com";
        Field lastOtpSentTimeField = OtpService.class.getDeclaredField("lastOtpSentTime");
        lastOtpSentTimeField.setAccessible(true);
        Map<String, LocalDateTime> map = (Map<String, LocalDateTime>) lastOtpSentTimeField.get(otpService);
        map.put(email, LocalDateTime.now());

        Method isRateLimited = OtpService.class.getDeclaredMethod("isRateLimited", String.class);
        isRateLimited.setAccessible(true);
        assertTrue((boolean) isRateLimited.invoke(otpService, email));
    }

    @Test
    void isRateLimited_PastLimit_ReturnsFalse() throws Exception {
        String email = "test@example.com";
        Field lastOtpSentTimeField = OtpService.class.getDeclaredField("lastOtpSentTime");
        lastOtpSentTimeField.setAccessible(true);
        Map<String, LocalDateTime> map = (Map<String, LocalDateTime>) lastOtpSentTimeField.get(otpService);
        map.put(email, LocalDateTime.now().minusSeconds(OtpService.OTP_RATE_LIMIT_SECONDS + 1));

        Method isRateLimited = OtpService.class.getDeclaredMethod("isRateLimited", String.class);
        isRateLimited.setAccessible(true);
        assertFalse((boolean) isRateLimited.invoke(otpService, email));
    }
}