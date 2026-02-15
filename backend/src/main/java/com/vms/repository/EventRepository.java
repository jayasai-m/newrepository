package com.vms.repository;

import com.vms.entity.Event;
import com.vms.entity.EventStatus;
import com.vms.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByStatus(EventStatus status);
    List<Event> findByOrganizer(User organizer);
}
