package com.clinic.appointment_service.dto.appointment;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookAppointmentDTO(
        @NotNull UUID patientId,
        @NotNull UUID doctorId,
        @NotNull @Positive Long timeSlotId,
        String reason
) {}