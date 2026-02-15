package com.vms.service;

import com.vms.dto.AuthDtos;
import com.vms.entity.Role;
import com.vms.entity.User;
import com.vms.repository.UserRepository;
import com.vms.security.JwtService;
import java.time.LocalDateTime;
import java.util.Random;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String requestOtp(AuthDtos.OtpRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseGet(User::new);
        user.setEmail(request.email());
        user.setOtp(String.valueOf(new Random().nextInt(900000) + 100000));
        user.setOtpExpiresAt(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        return user.getOtp();
    }

    public AuthDtos.AuthResponse signup(AuthDtos.SignupRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new IllegalArgumentException("OTP not requested"));
        if (user.getOtp() == null || !user.getOtp().equals(request.otp()) || LocalDateTime.now().isAfter(user.getOtpExpiresAt())) {
            throw new IllegalArgumentException("Invalid OTP");
        }
        if (request.role() == null) {
            throw new IllegalArgumentException("Role required");
        }
        if (request.role() == Role.ORGANIZER && (request.govtIdUrl() == null || request.govtIdUrl().isBlank())) {
            throw new IllegalArgumentException("Organizer must upload government ID");
        }
        user.setRole(request.role());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setGovtIdUrl(request.govtIdUrl());
        user.setVerified(true);
        user.setOtp(null);
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        userRepository.save(user);
        return new AuthDtos.AuthResponse(token, user.getEmail(), user.getRole());
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }
        return new AuthDtos.AuthResponse(jwtService.generateToken(user.getEmail(), user.getRole().name()), user.getEmail(), user.getRole());
    }
}
