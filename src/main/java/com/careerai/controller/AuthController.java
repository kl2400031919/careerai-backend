
package com.careerai.controller;

import org.springframework.web.bind.annotation.*;

import com.careerai.service.AuthService;
import com.careerai.dto.AuthResponse;
import com.careerai.dto.RegistrationRequest;
import com.careerai.dto.OtpVerificationRequest;
import com.careerai.entity.User;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Send OTP during registration
    @PostMapping("/register")
    public String register(@RequestBody RegistrationRequest request) {
        return authService.register(request);
    }

    // Verify OTP and complete registration
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody OtpVerificationRequest request) {
        return authService.verifyOtp(request);
    }

    // Resend OTP
    @PostMapping("/resend-otp")
    public String resendOtp(@RequestBody RegistrationRequest request) {
        return authService.resendOtp(request.getEmail());
    }

    // Login
    @PostMapping("/login")
    public AuthResponse login(@RequestBody User user) {
        return authService.login(
            user.getEmail(),
            user.getPassword()
        );
    }
}
