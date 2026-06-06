package com.codexcrm.platform.user;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public final class UserDtos {
    private UserDtos() {
    }

    public record UserRequest(@NotBlank String username, String email) {
    }

    public record UserResponse(UUID id, UUID tenantId, String username, String email, Instant createdAt) {
    }
}
