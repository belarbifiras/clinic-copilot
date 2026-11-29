package com.clinic.identity_service.configuration;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.identity_service.entity.Role;
import com.clinic.identity_service.entity.User;
import com.clinic.identity_service.repository.UserRepository;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;

    public DemoDataSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<UserSeed> seeds = List.of(
                new UserSeed("00000000-0000-4000-8000-000000000001", "Clinic", "Admin", "admin@clinic.tn", Role.ADMIN),
                new UserSeed("11111111-1111-1111-1111-111111111011", "Amira", "Ben Salem", "amira.bensalem@demo.clinic.test", Role.DOCTOR),
                new UserSeed("11111111-1111-1111-1111-111111111012", "Karim", "Trabelsi", "karim.trabelsi@demo.clinic.test", Role.DOCTOR),
                new UserSeed("11111111-1111-1111-1111-111111111013", "Salma", "Gharbi", "salma.gharbi@demo.clinic.test", Role.DOCTOR),
                new UserSeed("11111111-1111-1111-1111-111111111014", "Youssef", "Khelifi", "youssef.khelifi@demo.clinic.test", Role.DOCTOR),
                new UserSeed("11111111-1111-1111-1111-111111111015", "Ines", "Mansouri", "ines.mansouri@demo.clinic.test", Role.DOCTOR),
                new UserSeed("22222222-2222-4222-8222-222222222021", "Nadia", "Ben Salah", "nadia.bensalah@demo.clinic.test", Role.PATIENT),
                new UserSeed("22222222-2222-4222-8222-222222222022", "Mehdi", "Kacem", "mehdi.kacem@demo.clinic.test", Role.PATIENT),
                new UserSeed("22222222-2222-4222-8222-222222222023", "Sonia", "Mansour", "sonia.mansour@demo.clinic.test", Role.PATIENT)
        );

        for (UserSeed seed : seeds) {
            UUID id = UUID.fromString(seed.id());
            if (userRepository.existsById(id) || userRepository.existsByEmail(seed.email())) {
                continue;
            }
            User user = new User();
            user.setUserId(id);
            user.setFirstName(seed.firstName());
            user.setLastName(seed.lastName());
            user.setEmail(seed.email());
            user.setDateOfBirth(LocalDate.of(1985, 1, 1));
            user.setRole(seed.role());
            user.setIsActive(true);
            userRepository.save(user);
        }
    }

    private record UserSeed(String id, String firstName, String lastName, String email, Role role) {}
}
