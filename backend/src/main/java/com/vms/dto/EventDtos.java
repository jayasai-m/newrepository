package com.vms.dto;

import com.vms.entity.EnrollmentStatus;
import com.vms.entity.EventStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class EventDtos {
    public record EventRequest(@NotBlank String title, @NotBlank String description, @NotBlank String location, @NotNull LocalDate eventDate) {}
    public record EventResponse(Long id, String title, String description, String location, LocalDate eventDate, EventStatus status, String organizerEmail, LocalDateTime createdAt) {}
    public record EnrollmentResponse(Long enrollmentId, Long eventId, String title, EnrollmentStatus status) {}
    public record AttendanceRequest(@NotNull EnrollmentStatus status) {}
}
