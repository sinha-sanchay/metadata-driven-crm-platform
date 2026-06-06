package com.codexcrm.platform.workflow;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class WebhookWorkflowActionHandler implements WorkflowActionHandler {
    private final RestClient restClient;

    public WebhookWorkflowActionHandler(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Override
    public String type() {
        return "CALL_WEBHOOK";
    }

    @Override
    @CircuitBreaker(name = "workflowWebhook")
    public void execute(WorkflowExecutionContext context, Map<String, Object> config) {
        Object url = config.get("url");
        if (url == null) {
            return;
        }
        restClient.post().uri(url.toString()).body(Map.of(
                "objectName", context.objectName(),
                "recordId", context.recordId(),
                "after", context.after()
        )).retrieve().toBodilessEntity();
    }
}
