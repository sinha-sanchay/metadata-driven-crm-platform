package com.codexcrm.platform.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "crm.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DomainEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(DomainEventConsumer.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
    private final String dlqTopic;

    public DomainEventConsumer(KafkaTemplate<String, DomainEvent> kafkaTemplate, @Value("${crm.kafka.dlq-topic}") String dlqTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.dlqTopic = dlqTopic;
    }

    @KafkaListener(topics = "${crm.kafka.domain-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(DomainEvent event) {
        try {
            log.info("Consumed event type={} id={} tenant={} aggregate={}",
                    event.eventType(), event.eventId(), event.tenantId(), event.aggregateId());
        } catch (RuntimeException exception) {
            kafkaTemplate.send(dlqTopic, event.aggregateId(), event);
            throw exception;
        }
    }
}
