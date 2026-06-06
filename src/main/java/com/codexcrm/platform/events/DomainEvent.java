package com.codexcrm.platform.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DomainEvent(
        UUID eventId,
        UUID tenantId,
        String eventType,
        String aggregateType,
        String aggregateId,
        Map<String, Object> payload,
        String correlationId,
        Instant occurredAt
) {
    public static DomainEvent of(UUID tenantId, String eventType, String aggregateType, String aggregateId, Map<String, Object> payload) {
        return new DomainEvent(UUID.randomUUID(), tenantId, eventType, aggregateType, aggregateId, payload, UUID.randomUUID().toString(), Instant.now());
    }
}
