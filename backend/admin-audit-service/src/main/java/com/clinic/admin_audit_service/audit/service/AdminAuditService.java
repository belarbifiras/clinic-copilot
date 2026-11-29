package com.clinic.admin_audit_service.audit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.admin_audit_service.audit.dto.AuditEntry;
import com.clinic.admin_audit_service.audit.dto.AuditKind;
import com.clinic.admin_audit_service.audit.dto.AuditLogRequest;
import com.clinic.admin_audit_service.audit.entity.AuditLog;
import com.clinic.admin_audit_service.audit.repository.AuditLogRepository;

@Service
public class AdminAuditService {

    private final AuditLogRepository repository;

    public AdminAuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(AuditLogRequest request) {
        AuditLog log = new AuditLog();
        log.setActorId(request.actorId());
        log.setActorRole(request.actorRole());
        log.setAction(request.action());
        log.setResourceType(request.resourceType());
        log.setResourceId(request.resourceId());
        log.setResult(request.result());
        repository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditEntry> list() {
        return repository.findTop200ByOrderByTimestampDesc().stream().map(this::toEntry).toList();
    }

    private AuditEntry toEntry(AuditLog log) {
        String target = log.getResourceId() == null
                ? log.getResourceType()
                : log.getResourceType() + " " + log.getResourceId();
        return new AuditEntry(
                log.getId().toString(),
                log.getTimestamp().toString(),
                log.getActorRole() + " " + log.getActorId(),
                kindOf(log.getResourceType()),
                log.getAction() + " (" + log.getResult() + ")",
                target);
    }

    private AuditKind kindOf(String resourceType) {
        if (resourceType.contains("DOCTOR")) return AuditKind.DOCTOR;
        if (resourceType.contains("REVIEW")) return AuditKind.REVIEW;
        if (resourceType.contains("AUTH") || resourceType.contains("LOGIN")) return AuditKind.AUTH;
        return AuditKind.USER;
    }
}