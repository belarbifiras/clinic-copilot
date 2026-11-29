package com.clinic.admin_audit_service.audit.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AuditLogRequest(
        @NotNull UUID actorId,
        @NotBlank @Size(max = 20) String actorRole,
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "must be UPPER_SNAKE_CASE") String action,
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "must be UPPER_SNAKE_CASE") String resourceType,
        UUID resourceId,
        @NotBlank @Pattern(regexp = "SUCCESS|FAILURE|DENIED", message = "must be SUCCESS, FAILURE or DENIED") String result) {
}