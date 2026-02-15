package com.vms.repository;

import com.vms.entity.Certificate;
import com.vms.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByVolunteer(User volunteer);
}
