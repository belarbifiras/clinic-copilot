package com.clinic.appointment_service.dto.appointment;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponseDTO(
        Long id,
        UUID patientId,
        UUID doctorId,
        Long timeSlotId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status,
        String reason
) {}