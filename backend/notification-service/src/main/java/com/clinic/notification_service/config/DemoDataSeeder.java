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
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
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
                build("22222222-2222-4222-8222-222222222021", "APPOINTMENT_CONFIRMED", "Rendez-vous confirmé",
                        "Votre consultation avec Dr. Amira Ben Salem est confirmée.", "demo-appointment-1", false),
                build("22222222-2222-4222-8222-222222222021", "REMINDER", "Rappel de consultation",
                        "N'oubliez pas d'apporter vos dernières analyses médicales.", "demo-appointment-1", true),
                build("22222222-2222-4222-8222-222222222022", "APPOINTMENT_CONFIRMED", "Rendez-vous confirmé",
                        "Votre consultation avec Dr. Karim Trabelsi est confirmée.", "demo-appointment-2", false),
                build("22222222-2222-4222-8222-222222222022", "REMINDER", "Préparez votre consultation",
                        "Pensez à apporter les documents utiles à votre rendez-vous.", "demo-appointment-2", false),
                build("22222222-2222-4222-8222-222222222023", "APPOINTMENT_CONFIRMED", "Rendez-vous confirmé",
                        "Votre consultation avec Dr. Salma Gharbi est confirmée.", "demo-appointment-3", false),
                build("22222222-2222-4222-8222-222222222023", "REMINDER", "Rappel de consultation",
                        "Votre rendez-vous approche. Consultez votre agenda pour les détails.", "demo-appointment-3", true)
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
