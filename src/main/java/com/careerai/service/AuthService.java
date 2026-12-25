
package com.careerai.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.careerai.entity.User;
import com.careerai.entity.PendingRegistration;
import com.careerai.repository.UserRepository;
import com.careerai.repository.PendingRegistrationRepository;
import com.careerai.dto.AuthResponse;
import com.careerai.dto.RegistrationRequest;
import com.careerai.dto.OtpVerificationRequest;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRepository;
    private final EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            PendingRegistrationRepository pendingRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.pendingRepository = pendingRepository;
        this.emailService = emailService;
    }

    // Send registration OTP
    public String register(RegistrationRequest request) {

        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {

            return "Please fill all registration fields!";
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already registered!";
        }

        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        PendingRegistration pending = new PendingRegistration();

        pending.setName(request.getName());
        pending.setEmail(request.getEmail());
        pending.setPassword(passwordEncoder.encode(request.getPassword()));
        pending.setOtp(passwordEncoder.encode(otp));
        pending.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        pendingRepository.deleteByEmail(request.getEmail());
        pendingRepository.save(pending);

        try {
            emailService.sendOtpEmail(request.getEmail(), otp);
            return "OTP sent successfully to your email!";
        } catch (Exception e) {
            e.printStackTrace();
            pendingRepository.deleteByEmail(request.getEmail());
            return "Unable to send OTP. Please try again.";
        }
    }

    // Verify OTP and complete registration
    public String verifyOtp(OtpVerificationRequest request) {

        Optional<PendingRegistration> optional =
                pendingRepository.findByEmail(request.getEmail());

        if (optional.isEmpty()) {
            return "No pending registration found!";
        }

        PendingRegistration pending = optional.get();

        if (LocalDateTime.now().isAfter(pending.getExpiryTime())) {
            pendingRepository.delete(pending);
            return "OTP expired. Please register again!";
        }

        if (!passwordEncoder.matches(request.getOtp(), pending.getOtp())) {
            return "Invalid OTP!";
        }

        if (userRepository.existsByEmail(pending.getEmail())) {
            pendingRepository.delete(pending);
            return "Email already registered!";
        }

        User user = new User();

        user.setName(pending.getName());
        user.setEmail(pending.getEmail());
        user.setPassword(pending.getPassword());
        user.setRole("STUDENT");

        userRepository.save(user);
        pendingRepository.delete(pending);

        return "Registration successful!";
    }

    // Resend registration OTP
    public String resendOtp(String email) {

        Optional<PendingRegistration> optional =
                pendingRepository.findByEmail(email);

        if (optional.isEmpty()) {
            return "No pending registration found. Please register again!";
        }

        PendingRegistration pending = optional.get();

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1000000)
        );

        pending.setOtp(passwordEncoder.encode(otp));
        pending.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        pendingRepository.save(pending);

        try {
            emailService.sendOtpEmail(email, otp);
            return "New OTP sent successfully to your email!";
        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to resend OTP. Please try again.";
        }
    }

    // Login
    public AuthResponse login(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return new AuthResponse(
                    null, null, null, null,
                    "Invalid email or password!"
            );
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return new AuthResponse(
                    null, null, null, null,
                    "Invalid email or password!"
            );
        }

        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                "Login successful!"
        );
    }
}
