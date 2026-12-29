package com.sigap.backend.Availability.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sigap.backend.Availability.Entity.Availability;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    // Franjas vigentes de un profesor
    List<Availability> findAllByTeacherIdAndDeletedAtIsNull(Long teacherId);

    Optional<Availability> findByIdAndDeletedAtIsNull(Long id);
}
