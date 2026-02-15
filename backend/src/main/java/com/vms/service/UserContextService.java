package com.vms.service;

import com.vms.entity.User;
import com.vms.repository.UserRepository;
import com.vms.security.JwtService;
import org.springframework.stereotype.Service;

@Service
public class UserContextService {
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public UserContextService(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    public User currentUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing bearer token");
        }
        String email = jwtService.extractEmail(authHeader.substring(7));
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid token user"));
    }
}
