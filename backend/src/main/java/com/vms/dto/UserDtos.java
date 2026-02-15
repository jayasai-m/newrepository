package com.vms.dto;

import jakarta.validation.constraints.NotBlank;

public class UserDtos {
    public record ProfileResponse(String email, String name, String location, String profilePicUrl, String govtIdUrl) {}
    public record ProfileUpdateRequest(String name, String location, String profilePicUrl) {}
    public record PasswordResetRequest(@NotBlank String oldPassword, @NotBlank String newPassword) {}
    public record CertificateResponse(Long id, String eventTitle, String certificateUrl, String issuedAt) {}
}
