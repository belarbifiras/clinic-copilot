
package com.clinic.appointment_service.repository;

import com.clinic.appointment_service.entity.AvailabilityException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AvailabilityExceptionRepository
        extends JpaRepository<AvailabilityException, Long> {

    List<AvailabilityException> findByDoctorId(UUID doctorId);

    List<AvailabilityException> findByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID doctorId,
            LocalDate date,
            LocalDate dateAgain
    );
}
