package com.clinic.notification_service.config;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.notification_service.entity.Notification;
import com.clinic.notification_service.repository.NotificationRepository;

/** Seeds demo notifications when the notifications table is empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    private final NotificationRepository notificationRepository;

    public DemoDataSeeder(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (notificationRepository.count() > 0) {
            return;
        }

        notificationRepository.saveAll(List.of(
                build("seed-patient-1", "APPOINTMENT_CONFIRMED", "Rendez-vous confirmé",
                        "Votre consultation avec Dr. Amira Ben Salem est confirmée.", "seed-appt-1", false),
                build("seed-patient-1", "REMINDER", "Rappel de consultation",
                        "N'oubliez pas d'apporter vos dernières analyses médicales.", "seed-appt-1", true)
        ));
    }

    private Notification build(String userId, String type, String title, String message, String refId, boolean seen) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setReferenceId(refId);
        n.setSeen(seen);
        return n;
    }
}
