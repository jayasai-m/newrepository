package com.vms.controller;

import com.vms.dto.UserDtos;
import com.vms.service.UserContextService;
import com.vms.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final UserContextService userContextService;

    public UserController(UserService userService, UserContextService userContextService) {
        this.userService = userService;
        this.userContextService = userContextService;
    }

    @GetMapping("/me")
    public UserDtos.ProfileResponse me(@RequestHeader("Authorization") String authorization) {
        return userService.profile(userContextService.currentUser(authorization));
    }

    @PatchMapping("/me")
    public UserDtos.ProfileResponse update(@RequestHeader("Authorization") String authorization,
                                           @RequestBody UserDtos.ProfileUpdateRequest request) {
        return userService.updateProfile(userContextService.currentUser(authorization), request);
    }

    @PostMapping("/me/reset-password")
    public void resetPassword(@RequestHeader("Authorization") String authorization,
                              @Valid @RequestBody UserDtos.PasswordResetRequest request) {
        userService.resetPassword(userContextService.currentUser(authorization), request);
    }

    @GetMapping("/me/certificates")
    public List<UserDtos.CertificateResponse> certificates(@RequestHeader("Authorization") String authorization) {
        return userService.volunteerCertificates(userContextService.currentUser(authorization));
    }
}
