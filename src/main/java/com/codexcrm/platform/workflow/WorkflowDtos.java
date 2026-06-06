package com.codexcrm.platform.workflow;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class WorkflowDtos {
    private WorkflowDtos() {
    }

    public record ActionRequest(
            @NotBlank String actionType,
            Map<String, Object> actionConfig,
            int executionOrder
    ) {
    }

    public record WorkflowRequest(
            @NotBlank String objectName,
            @NotBlank String name,
            @NotBlank String triggerType,
            @NotBlank String conditionExpression,
            @NotEmpty @Valid List<ActionRequest> actions
    ) {
    }

    public record WorkflowResponse(
            UUID id,
            String objectName,
            String name,
            String triggerType,
            String conditionExpression,
            List<ActionRequest> actions
    ) {
    }
}
