package com.vms.dto;

import com.vms.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record SignupRequest(@Email String email, @NotBlank String otp, @NotBlank String password, Role role, String govtIdUrl) {}
    public record OtpRequest(@Email String email) {}
    public record LoginRequest(@Email String email, @NotBlank String password) {}
    public record AuthResponse(String token, String email, Role role) {}
}
