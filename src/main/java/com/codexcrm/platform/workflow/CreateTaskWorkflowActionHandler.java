package com.codexcrm.platform.workflow;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.codexcrm.platform.events.DomainEventPublisher;

@Component
@ConditionalOnProperty(prefix = "crm.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CreateTaskWorkflowActionHandler implements WorkflowActionHandler {
    private final DomainEventPublisher domainEventPublisher;

    public CreateTaskWorkflowActionHandler(DomainEventPublisher domainEventPublisher) {
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public String type() {
        return "CREATE_TASK";
    }

    @Override
    public void execute(WorkflowExecutionContext context, Map<String, Object> config) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("subject", config.get("subject"));
        payload.put("record", context.after());
        domainEventPublisher.publishRecordEvent("TaskCreatedEvent", context.objectName(), context.recordId(), payload);
    }
}
