package com.codexcrm.platform.records;

import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class RecordDtos {
    private RecordDtos() {
    }

    public record RecordRequest(@NotEmpty Map<String, Object> fields) {
    }

    public record RecordResponse(
            UUID id,
            String objectName,
            int metadataVersion,
            Map<String, Object> fields,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
