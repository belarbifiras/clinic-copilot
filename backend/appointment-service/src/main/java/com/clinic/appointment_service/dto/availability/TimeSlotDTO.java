package com.clinic.appointment_service.dto.availability;

import java.time.LocalDateTime;
import java.util.UUID;

public class TimeSlotDTO {
    private Long id;
    private UUID doctorId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public TimeSlotDTO() {
    }

    public TimeSlotDTO(Long id, UUID doctorId, LocalDateTime startTime, LocalDateTime endTime,
            String status) {
        this.id = id;
        this.doctorId = doctorId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}