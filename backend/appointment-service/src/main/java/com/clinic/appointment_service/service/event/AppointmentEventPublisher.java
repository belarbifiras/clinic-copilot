package com.clinic.appointment_service.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    @Value("${app.kafka.topic:appointment-events}")
    private String kafkaTopic;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-keys.booked}")
    private String bookedKey;

    @Value("${app.rabbitmq.routing-keys.cancelled}")
    private String cancelledKey;

    @Value("${app.rabbitmq.routing-keys.rescheduled}")
    private String rescheduledKey;

    @Value("${app.rabbitmq.routing-keys.completed}")
    private String completedKey;

    public void publishBooked(Long appointmentId, Long patientId, Long doctorId, String startTime) {
        publish(bookedKey, Map.of(
                "appointmentId", appointmentId,
                "patientId", patientId,
                "doctorId", doctorId,
                "startTime", startTime));
    }

    public void publishCancelled(Long appointmentId, String reason) {
        publish(cancelledKey, Map.of(
                "appointmentId", appointmentId,
                "reason", reason));
    }

    public void publishRescheduled(Long appointmentId, String oldStart, String newStart) {
        publish(rescheduledKey, Map.of(
                "appointmentId", appointmentId,
                "oldStart", oldStart,
                "newStart", newStart));
    }

    public void publishCompleted(Long appointmentId, Long doctorId) {
        publish(completedKey, Map.of(
                "appointmentId", appointmentId,
                "doctorId", doctorId));
    }

    private void publish(String routingKey, Map<String, Object> payload) {
        Map<String, Object> enriched = new HashMap<>(payload);
        enriched.putIfAbsent("eventType", routingKey);
        log.info("Publishing event (RabbitMQ + Kafka topic={}): {} | payload: {}", kafkaTopic, routingKey, enriched);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, enriched);
        } catch (Exception e) {
            log.warn("RabbitMQ publish skipped: {}", e.getMessage());
        }
        try {
            kafkaTemplate.send(kafkaTopic, routingKey, enriched);
        } catch (Exception e) {
            log.warn("Kafka publish failed: {}", e.getMessage());
        }
    }
}