
package com.clinic.appointment_service.controller;

import com.clinic.appointment_service.dto.appointment.AppointmentResponseDTO;
import com.clinic.appointment_service.dto.appointment.BookAppointmentDTO;
import com.clinic.appointment_service.dto.appointment.RescheduleDTO;
import com.clinic.appointment_service.service.appointment.BookingService;
import com.clinic.appointment_service.service.appointment.CancellationService;
import com.clinic.appointment_service.service.appointment.RescheduleService;
import com.clinic.appointment_service.service.event.AppointmentEventPublisher;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "Gestion des rendez-vous")
@Validated
public class AppointmentController {

    private final BookingService bookingService;
    private final CancellationService cancellationService;
    private final RescheduleService rescheduleService;
    private final AppointmentEventPublisher eventPublisher;

    public AppointmentController(
            BookingService bookingService,
            CancellationService cancellationService,
            RescheduleService rescheduleService,
            AppointmentEventPublisher eventPublisher) {
        this.bookingService = bookingService;
        this.cancellationService = cancellationService;
        this.rescheduleService = rescheduleService;
        this.eventPublisher = eventPublisher;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> book(
            @Valid @RequestBody BookAppointmentDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.book(dto));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponseDTO> cancel(
            @PathVariable Long id,
            @RequestParam @NotBlank String reason) {

        return ResponseEntity.ok(
                cancellationService.cancel(id, reason));
    }

    @PostMapping("/{id}/reschedule")
    public ResponseEntity<AppointmentResponseDTO> reschedule(
            @PathVariable Long id,
            @Valid @RequestBody RescheduleDTO dto) {

        return ResponseEntity.ok(
                rescheduleService.reschedule(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(bookingService.getById(id));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getByPatient(
            @PathVariable Long patientId) {

        return ResponseEntity.ok(
                bookingService.getByPatient(patientId));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getByDoctor(
            @PathVariable Long doctorId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to) {

        return ResponseEntity.ok(
                bookingService.getByDoctor(doctorId, from, to));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AppointmentResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam @NotBlank String status) {

        return ResponseEntity.ok(
                bookingService.updateStatus(id, status));
    }

    @PostMapping("/kafka-test")
    public ResponseEntity<Map<String, Object>> testKafka(
            @RequestParam(defaultValue = "999") Long appointmentId,
            @RequestParam(defaultValue = "1") Long patientId,
            @RequestParam(defaultValue = "1") Long doctorId) {
        String startTime = LocalDateTime.now().plusDays(1).toString();
        eventPublisher.publishBooked(appointmentId, patientId, doctorId, startTime);
        return ResponseEntity.ok(Map.of(
                "status", "PUBLISHED",
                "topic", "appointment-events",
                "appointmentId", appointmentId,
                "patientId", patientId,
                "doctorId", doctorId,
                "startTime", startTime
        ));
    }
}
