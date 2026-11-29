package com.clinic.reviews_feedback_service.review.config;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.reviews_feedback_service.review.entity.Review;
import com.clinic.reviews_feedback_service.review.entity.ReviewStatus;
import com.clinic.reviews_feedback_service.review.repository.ReviewRepository;

/** Seeds demo reviews when the reviews table is empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    private final ReviewRepository reviewRepository;

    public DemoDataSeeder(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (reviewRepository.count() > 0) {
            return;
        }

        UUID doc1 = UUID.fromString("11111111-1111-1111-1111-111111111101");
        UUID doc2 = UUID.fromString("11111111-1111-1111-1111-111111111102");

        reviewRepository.saveAll(List.of(
                buildReview(doc1, "seed-patient-1", "Nadia B.", 5,
                        "Médecin très à l'écoute, explications claires et prise en charge rapide."),
                buildReview(doc1, "seed-patient-2", "Mehdi K.", 4,
                        "Bon accueil au cabinet, peu d'attente."),
                buildReview(doc2, "seed-patient-3", "Sonia M.", 5,
                        "Suivi cardiologique rigoureux et rassurant.")
        ));
    }

    private Review buildReview(UUID doctorId, String patientId, String authorName, int rating, String comment) {
        Review r = new Review();
        r.setDoctorId(doctorId);
        r.setPatientId(patientId);
        r.setAuthorName(authorName);
        r.setRating(rating);
        r.setComment(comment);
        r.setStatus(ReviewStatus.PUBLISHED);
        return r;
    }
}
