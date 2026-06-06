package com.codexcrm.platform.workflow;

import java.util.Map;
import java.util.UUID;

public interface WorkflowActionHandler {
    String type();

    void execute(WorkflowExecutionContext context, Map<String, Object> config);

    record WorkflowExecutionContext(
            UUID recordId,
            String objectName,
            Map<String, Object> before,
            Map<String, Object> after
    ) {
    }
}
