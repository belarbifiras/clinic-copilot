package com.clinic.admin_audit_service.audit.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.clinic.admin_audit_service.audit.dto.AuditLogRequest;
import com.clinic.admin_audit_service.audit.service.AdminAuditService;

import jakarta.validation.Valid;

/** Service-to-service endpoint. Not routed by the gateway; protected by X-Internal-Api-Key. */
@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    private final AdminAuditService service;

    public AuditLogController(AdminAuditService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void record(@Valid @RequestBody AuditLogRequest request) {
        service.record(request);
    }
}