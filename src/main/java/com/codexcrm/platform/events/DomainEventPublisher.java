package com.codexcrm.platform.events;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.codexcrm.platform.tenant.TenantContext;

@Service
@ConditionalOnProperty(prefix = "crm.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DomainEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(DomainEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
    private final String topic;

    public DomainEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate, @Value("${crm.kafka.domain-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishRecordEvent(String eventType, String objectName, UUID recordId, Map<String, Object> payload) {
        DomainEvent event = DomainEvent.of(TenantContext.tenantId(), eventType, objectName, recordId.toString(), payload);
        kafkaTemplate.send(topic, event.tenantId() + ":" + objectName + ":" + recordId, event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to publish event {} for aggregate {}", event.eventId(), event.aggregateId(), error);
                    } else {
                        log.info("Published event type={} id={} tenant={}", event.eventType(), event.eventId(), event.tenantId());
                    }
                });
    }
}
