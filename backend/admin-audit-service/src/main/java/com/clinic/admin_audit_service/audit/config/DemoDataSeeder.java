package com.clinic.admin_audit_service.audit.config;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.clinic.admin_audit_service.audit.entity.AuditLog;
import com.clinic.admin_audit_service.audit.repository.AuditLogRepository;

/** Seeds initial audit log entries when the audit_logs table is empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    private final AuditLogRepository auditLogRepository;

    public DemoDataSeeder(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (auditLogRepository.count() > 0) {
            return;
        }

        UUID adminId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID docId = UUID.fromString("11111111-1111-1111-1111-111111111101");

        auditLogRepository.saveAll(List.of(
                build(adminId, "ADMIN", "DOCTOR_VERIFIED", "DOCTOR", docId, "SUCCESS"),
                build(adminId, "ADMIN", "ADMIN_LOGIN", "AUTH", null, "SUCCESS")
        ));
    }

    private AuditLog build(UUID actorId, String role, String action, String resourceType, UUID resourceId, String result) {
        AuditLog log = new AuditLog();
        log.setActorId(actorId);
        log.setActorRole(role);
        log.setAction(action);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setResult(result);
        return log;
    }
}
