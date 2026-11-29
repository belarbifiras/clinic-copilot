package com.clinic.patient_profile.config;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.patient_profile.entity.PatientProfile;
import com.clinic.patient_profile.repository.PatientProfileRepository;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private final PatientProfileRepository repository;

    public DemoDataSeeder(PatientProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<PatientSeed> patients = List.of(
                new PatientSeed("22222222-2222-4222-8222-222222222021", "+216 20 000 021", "12 Rue de Tunis, Tunis"),
                new PatientSeed("22222222-2222-4222-8222-222222222022", "+216 20 000 022", "8 Avenue de Sousse, Sousse"),
                new PatientSeed("22222222-2222-4222-8222-222222222023", "+216 20 000 023", "4 Rue de Sfax, Sfax")
        );
        for (PatientSeed seed : patients) {
            UUID userId = UUID.fromString(seed.userId());
            if (repository.existsByUserId(userId)) {
                continue;
            }
            PatientProfile profile = new PatientProfile();
            profile.setUserId(userId);
            profile.setPhoneNumber(seed.phone());
            profile.setAddress(seed.address());
            repository.save(profile);
        }
    }

    private record PatientSeed(String userId, String phone, String address) {}
}
