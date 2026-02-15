package com.vms.service;

import com.vms.dto.UserDtos;
import com.vms.entity.Role;
import com.vms.entity.User;
import com.vms.repository.CertificateRepository;
import com.vms.repository.UserRepository;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CertificateRepository certificateRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, CertificateRepository certificateRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.certificateRepository = certificateRepository;
    }

    public UserDtos.ProfileResponse profile(User user) {
        return new UserDtos.ProfileResponse(user.getEmail(), user.getName(), user.getLocation(), user.getProfilePicUrl(), user.getGovtIdUrl());
    }

    public UserDtos.ProfileResponse updateProfile(User user, UserDtos.ProfileUpdateRequest request) {
        if (request.name() != null) user.setName(request.name());
        if (request.location() != null) user.setLocation(request.location());
        if (request.profilePicUrl() != null) user.setProfilePicUrl(request.profilePicUrl());
        userRepository.save(user);
        return profile(user);
    }

    public void resetPassword(User user, UserDtos.PasswordResetRequest req) {
        if (!passwordEncoder.matches(req.oldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password mismatch");
        }
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
    }

    public List<UserDtos.CertificateResponse> volunteerCertificates(User user) {
        if (user.getRole() != Role.VOLUNTEER) {
            throw new IllegalArgumentException("Only volunteer can view certificates");
        }
        return certificateRepository.findByVolunteer(user).stream()
                .map(c -> new UserDtos.CertificateResponse(c.getId(), c.getEvent().getTitle(), c.getCertificateUrl(),
                        c.getIssuedAt().format(DateTimeFormatter.ISO_DATE_TIME)))
                .toList();
    }
}
