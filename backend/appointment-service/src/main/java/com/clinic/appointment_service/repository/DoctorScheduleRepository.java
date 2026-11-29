package com.clinic.appointment_service.repository;

import com.clinic.appointment_service.entity.DoctorSchedule;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DoctorScheduleRepository
        extends JpaRepository<DoctorSchedule, Long> {

    List<DoctorSchedule> findByDoctorIdAndIsActiveTrue(UUID doctorId);

    List<DoctorSchedule> findByDoctorId(UUID doctorId);

    List<DoctorSchedule> findByDoctorIdAndIsActiveTrueOrderByDayOfWeekAscStartTimeAsc(
            UUID doctorId);

    List<DoctorSchedule> findByDoctorIdOrderByDayOfWeekAscStartTimeAsc(
            UUID doctorId);

    /**
     * Locks the doctor's active schedules while generating slots.
     * Concurrent generation requests for the same doctor must wait.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM DoctorSchedule s
            WHERE s.doctorId = :doctorId
              AND s.isActive = true
            ORDER BY s.id ASC
            """)
    List<DoctorSchedule> findActiveSchedulesForDoctorForUpdate(
            @Param("doctorId") UUID doctorId);
}