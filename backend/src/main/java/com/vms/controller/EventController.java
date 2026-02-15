package com.vms.controller;

import com.vms.dto.EventDtos;
import com.vms.entity.EnrollmentStatus;
import com.vms.entity.User;
import com.vms.service.EventService;
import com.vms.service.UserContextService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;
    private final UserContextService userContextService;

    public EventController(EventService eventService, UserContextService userContextService) {
        this.eventService = eventService;
        this.userContextService = userContextService;
    }

    @GetMapping("/available")
    public List<EventDtos.EventResponse> availableEvents() {
        return eventService.availableEvents();
    }

    @GetMapping("/my")
    public List<EventDtos.EventResponse> myEvents(@RequestHeader("Authorization") String authorization) {
        User user = userContextService.currentUser(authorization);
        return eventService.organizerEvents(user);
    }

    @PostMapping
    public EventDtos.EventResponse create(@RequestHeader("Authorization") String authorization, @Valid @RequestBody EventDtos.EventRequest request) {
        return eventService.createEvent(userContextService.currentUser(authorization), request);
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        eventService.deleteEvent(userContextService.currentUser(authorization), id);
    }

    @PostMapping("/{id}/enroll")
    public EventDtos.EnrollmentResponse enroll(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        return eventService.enroll(userContextService.currentUser(authorization), id);
    }

    @GetMapping("/enrollments")
    public List<EventDtos.EnrollmentResponse> volunteerEnrollments(@RequestHeader("Authorization") String authorization) {
        return eventService.volunteerEnrollments(userContextService.currentUser(authorization));
    }

    @PatchMapping("/attendance/{enrollmentId}")
    public void markAttendance(@RequestHeader("Authorization") String authorization,
                               @PathVariable Long enrollmentId,
                               @Valid @RequestBody EventDtos.AttendanceRequest request) {
        EnrollmentStatus status = request.status();
        eventService.markAttendance(userContextService.currentUser(authorization), enrollmentId, status);
    }
}
