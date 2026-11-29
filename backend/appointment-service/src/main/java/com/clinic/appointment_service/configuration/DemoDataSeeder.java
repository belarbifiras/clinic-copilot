package com.clinic.appointment_service.configuration;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.appointment_service.entity.Appointment;
import com.clinic.appointment_service.repository.AppointmentRepository;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private final AppointmentRepository repository;

    public DemoDataSeeder(AppointmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }

        LocalDateTime today = LocalDateTime.now().withSecond(0).withNano(0);
        List<Appointment> appointments = List.of(
                appointment("22222222-2222-4222-8222-222222222021", "11111111-1111-1111-1111-111111111101", today.plusDays(2).withHour(10), "Consultation de suivi", Appointment.AppointmentStatus.BOOKED),
                appointment("22222222-2222-4222-8222-222222222022", "11111111-1111-1111-1111-111111111102", today.plusDays(4).withHour(14), "Contrôle de routine", Appointment.AppointmentStatus.BOOKED),
                appointment("22222222-2222-4222-8222-222222222023", "11111111-1111-1111-1111-111111111103", today.plusDays(7).withHour(9), "Consultation pédiatrique", Appointment.AppointmentStatus.BOOKED),
                appointment("22222222-2222-4222-8222-222222222021", "11111111-1111-1111-1111-111111111104", today.minusDays(3).withHour(11), "Suivi dermatologique", Appointment.AppointmentStatus.COMPLETED),
                appointment("22222222-2222-4222-8222-222222222022", "11111111-1111-1111-1111-111111111105", today.plusDays(10).withHour(15), "Consultation neurologique", Appointment.AppointmentStatus.BOOKED),
                appointment("22222222-2222-4222-8222-222222222023", "11111111-1111-1111-1111-111111111101", today.minusDays(1).withHour(10), "Rendez-vous annulé de démonstration", Appointment.AppointmentStatus.CANCELLED)
        );
        repository.saveAll(appointments);
    }

    private Appointment appointment(String patientId, String doctorId, LocalDateTime start, String reason,
            Appointment.AppointmentStatus status) {
        Appointment appointment = new Appointment();
        appointment.setPatientId(UUID.fromString(patientId));
        appointment.setDoctorId(UUID.fromString(doctorId));
        appointment.setStartTime(start);
        appointment.setEndTime(start.plusMinutes(30));
        appointment.setStatus(status);
        appointment.setReason(reason);
        return appointment;
    }
}
