package com.clinic.api_gateway;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gateway")
public class SoaVerificationController {

    private final RestClient restClient;

    @Value("${clinic.config.message:Configuration locale par défaut}")
    private String configMessage;

    @Value("${clinic.config.environment:local}")
    private String configEnvironment;

    @Value("${DOCTOR_DIRECTORY_URL:${DOCTOR_URL:http://localhost:8082}}")
    private String doctorDirectoryUrl;

    public SoaVerificationController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /** Permet de tester avec Postman que api-gateway lit bien la config depuis config-server. */
    @GetMapping("/config")
    public Map<String, Object> getConfigStatus() {
        return Map.of(
                "service", "api-gateway",
                "configMessage", configMessage,
                "environment", configEnvironment
        );
    }

    /** Permet de tester avec Postman le Circuit Breaker Resilience4j + Fallback vers doctor-directory-service. */
    @GetMapping("/resilience/doctors")
    @CircuitBreaker(name = "directoryService", fallbackMethod = "directoryFallback")
    public Map<String, Object> getDoctorsWithCircuitBreaker() {
        Object response = restClient.get()
                .uri(doctorDirectoryUrl + "/api/directory/doctors")
                .retrieve()
                .body(Object.class);
        return Map.of(
                "status", "UP",
                "circuitBreaker", "directoryService",
                "source", doctorDirectoryUrl,
                "data", response != null ? response : Map.of()
        );
    }

    public Map<String, Object> directoryFallback(Throwable throwable) {
        return Map.of(
                "status", "FALLBACK",
                "circuitBreaker", "directoryService",
                "message", "Service doctor-directory temporairement indisponible — réponse de secours Resilience4j",
                "reason", throwable != null && throwable.getMessage() != null ? throwable.getMessage() : "Service unavailable",
                "doctors", List.of()
        );
    }
}
