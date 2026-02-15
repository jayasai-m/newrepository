package com.vms.service;

import com.vms.dto.EventDtos;
import com.vms.entity.*;
import com.vms.repository.EnrollmentRepository;
import com.vms.repository.EventRepository;
import com.vms.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository, EnrollmentRepository enrollmentRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
    }

    public EventDtos.EventResponse createEvent(User organizer, EventDtos.EventRequest req) {
        if (organizer.getRole() != Role.ORGANIZER && organizer.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only organizer/admin can create event");
        }
        Event event = new Event();
        event.setTitle(req.title());
        event.setDescription(req.description());
        event.setLocation(req.location());
        event.setEventDate(req.eventDate());
        event.setOrganizer(organizer);
        eventRepository.save(event);
        return map(event);
    }

    public void deleteEvent(User user, Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow();
        if (user.getRole() == Role.ORGANIZER && !event.getOrganizer().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot delete others events");
        }
        if (user.getRole() == Role.VOLUNTEER) {
            throw new IllegalArgumentException("Volunteer cannot delete events");
        }
        eventRepository.delete(event);
    }

    public List<EventDtos.EventResponse> availableEvents() {
        return eventRepository.findByStatus(EventStatus.AVAILABLE).stream().map(this::map).toList();
    }

    public EventDtos.EnrollmentResponse enroll(User volunteer, Long eventId) {
        if (volunteer.getRole() != Role.VOLUNTEER) {
            throw new IllegalArgumentException("Only volunteers can enroll");
        }
        Event event = eventRepository.findById(eventId).orElseThrow();
        if (enrollmentRepository.findByEventAndVolunteer(event, volunteer).isPresent()) {
            throw new IllegalArgumentException("Already enrolled");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setEvent(event);
        enrollment.setVolunteer(volunteer);
        enrollmentRepository.save(enrollment);
        return new EventDtos.EnrollmentResponse(enrollment.getId(), event.getId(), event.getTitle(), enrollment.getStatus());
    }

    public List<EventDtos.EnrollmentResponse> volunteerEnrollments(User volunteer) {
        return enrollmentRepository.findByVolunteer(volunteer).stream()
                .map(e -> new EventDtos.EnrollmentResponse(e.getId(), e.getEvent().getId(), e.getEvent().getTitle(), e.getStatus()))
                .toList();
    }

    public void markAttendance(User actor, Long enrollmentId, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId).orElseThrow();
        if (actor.getRole() == Role.ORGANIZER && !enrollment.getEvent().getOrganizer().getId().equals(actor.getId())) {
            throw new IllegalArgumentException("Cannot mark attendance for other organizer events");
        }
        if (actor.getRole() == Role.VOLUNTEER) {
            throw new IllegalArgumentException("Unauthorized");
        }
        enrollment.setStatus(status);
        enrollmentRepository.save(enrollment);
    }

    public List<EventDtos.EventResponse> organizerEvents(User organizer) {
        return eventRepository.findByOrganizer(organizer).stream().map(this::map).toList();
    }

    private EventDtos.EventResponse map(Event event) {
        return new EventDtos.EventResponse(event.getId(), event.getTitle(), event.getDescription(), event.getLocation(),
                event.getEventDate(), event.getStatus(), event.getOrganizer().getEmail(), event.getCreatedAt());
    }
}
