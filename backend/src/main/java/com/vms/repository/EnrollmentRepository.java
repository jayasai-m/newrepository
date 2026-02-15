package com.vms.repository;

import com.vms.entity.Enrollment;
import com.vms.entity.Event;
import com.vms.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByVolunteer(User volunteer);
    Optional<Enrollment> findByEventAndVolunteer(Event event, User volunteer);
    List<Enrollment> findByEvent(Event event);
}
