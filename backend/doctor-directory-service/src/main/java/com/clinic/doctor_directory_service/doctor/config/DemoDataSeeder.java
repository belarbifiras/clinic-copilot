package com.clinic.doctor_directory_service.doctor.config;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.doctor_directory_service.doctor.entity.Doctor;
import com.clinic.doctor_directory_service.doctor.entity.Language;
import com.clinic.doctor_directory_service.doctor.entity.ProfessionalStatus;
import com.clinic.doctor_directory_service.doctor.entity.Specialty;
import com.clinic.doctor_directory_service.doctor.entity.VerificationStatus;
import com.clinic.doctor_directory_service.doctor.repository.DoctorRepository;
import com.clinic.doctor_directory_service.doctor.repository.LanguageRepository;
import com.clinic.doctor_directory_service.doctor.repository.SpecialtyRepository;

/** Seeds demo verified doctors when the directory is empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    private final LanguageRepository languageRepository;

    public DemoDataSeeder(
            DoctorRepository doctorRepository,
            SpecialtyRepository specialtyRepository,
            LanguageRepository languageRepository) {
        this.doctorRepository = doctorRepository;
        this.specialtyRepository = specialtyRepository;
        this.languageRepository = languageRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (doctorRepository.count() > 0) {
            return;
        }

        Specialty general = specialtyRepository.findByCode("GENERAL_MEDICINE").orElse(null);
        Specialty cardio = specialtyRepository.findByCode("CARDIOLOGY").orElse(null);
        Specialty derm = specialtyRepository.findByCode("DERMATOLOGY").orElse(null);
        Specialty peds = specialtyRepository.findByCode("PEDIATRICS").orElse(null);
        Specialty neuro = specialtyRepository.findByCode("NEUROLOGY").orElse(null);

        Language fr = languageRepository.findById("fr").orElse(null);
        Language ar = languageRepository.findById("ar").orElse(null);
        Language en = languageRepository.findById("en").orElse(null);

        List<Doctor> doctors = List.of(
                buildDoctor("11111111-1111-1111-1111-111111111011", "11111111-1111-1111-1111-111111111101", "Amira", "Ben Salem", "Dr.",
                        "Médecin généraliste avec 12 ans d'expérience en suivi familial et orientation préventive.",
                        "TN-MED-1001", 12, "+216 71 234 501",
                        "45 Avenue Habib Bourguiba", "Tunis", "Tunis", "1000", 36.7992, 10.1802,
                        general, fr, ar),
                buildDoctor("11111111-1111-1111-1111-111111111012", "11111111-1111-1111-1111-111111111102", "Karim", "Trabelsi", "Dr.",
                        "Cardiologue spécialisé en hypertension, échocardiographie et prévention cardiovasculaire.",
                        "TN-MED-1002", 15, "+216 71 890 112",
                        "18 Rue du Lac Léman", "Les Berges du Lac", "Tunis", "1053", 36.8355, 10.2330,
                        cardio, fr, ar, en),
                buildDoctor("11111111-1111-1111-1111-111111111013", "11111111-1111-1111-1111-111111111103", "Salma", "Gharbi", "Dr.",
                        "Pédiatre dédiée au suivi du nourrisson, vaccinations et urgences pédiatriques courantes.",
                        "TN-MED-1003", 9, "+216 73 441 220",
                        "12 Avenue de l'Environnement", "Sousse", "Sousse", "4000", 35.8256, 10.6369,
                        peds, fr, ar),
                buildDoctor("11111111-1111-1111-1111-111111111014", "11111111-1111-1111-1111-111111111104", "Youssef", "Khelifi", "Dr.",
                        "Dermatologue traitant les pathologies cutanées aiguës, allergies et suivi dermatologique.",
                        "TN-MED-1004", 11, "+216 74 210 330",
                        "88 Route de Gremda", "Sfax", "Sfax", "3000", 34.7406, 10.7603,
                        derm, fr, ar),
                buildDoctor("11111111-1111-1111-1111-111111111015", "11111111-1111-1111-1111-111111111105", "Ines", "Mansouri", "Dr.",
                        "Neurologue spécialisée dans les migraines, troubles du sommeil et bilans neurologiques.",
                        "TN-MED-1005", 14, "+216 71 710 445",
                        "22 Avenue Hédi Nouira", "Ariana", "Ariana", "2037", 36.8625, 10.1956,
                        neuro, fr, ar, en)
        );

        doctorRepository.saveAll(doctors);
    }

    private Doctor buildDoctor(
            String userId, String doctorId, String firstName, String lastName, String title, String bio,
            String license, int years, String phone, String address, String city,
            String governorate, String postalCode, double lat, double lng,
            Specialty primarySpecialty, Language... langs) {
        Doctor d = new Doctor();
        d.setId(java.util.UUID.fromString(doctorId));
        d.setUserId(userId);
        d.setFirstName(firstName);
        d.setLastName(lastName);
        d.setTitle(title);
        d.setBio(bio);
        d.setLicenseNumber(license);
        d.setYearsExperience(years);
        d.setPhone(phone);
        d.setAddressLine(address);
        d.setCity(city);
        d.setGovernorate(governorate);
        d.setPostalCode(postalCode);
        d.setLatitude(lat);
        d.setLongitude(lng);
        d.setVerificationStatus(VerificationStatus.VERIFIED);
        d.setProfessionalStatus(ProfessionalStatus.ACTIVE);
        if (primarySpecialty != null) {
            d.addSpecialty(primarySpecialty, true);
        }
        for (Language lang : langs) {
            if (lang != null) {
                d.getLanguages().add(lang);
            }
        }
        return d;
    }
}
