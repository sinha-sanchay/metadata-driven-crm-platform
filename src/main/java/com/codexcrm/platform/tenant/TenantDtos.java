package com.codexcrm.platform.tenant;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public final class TenantDtos {
    private TenantDtos() {
    }

    public record TenantRequest(@NotBlank String name) {
    }

    public record TenantResponse(UUID id, String name, Instant createdAt) {
    }
}
