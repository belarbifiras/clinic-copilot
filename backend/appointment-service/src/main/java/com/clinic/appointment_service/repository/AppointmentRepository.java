
package com.clinic.appointment_service.repository;

import com.clinic.appointment_service.entity.Appointment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByStartTimeDesc(UUID patientId);

    List<Appointment> findByPatientIdAndStartTimeBetween(
            UUID patientId,
            LocalDateTime from,
            LocalDateTime to
    );

    List<Appointment> findByDoctorIdAndStartTimeBetween(
            UUID doctorId,
            LocalDateTime from,
            LocalDateTime to
    );

    boolean existsByTimeSlotId(Long timeSlotId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") Long id);
}
