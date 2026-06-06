package com.codexcrm.platform.workflow;

import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.records.RecordTrigger;
import com.codexcrm.platform.tenant.TenantContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkflowEngine {
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final WorkflowRepository workflowRepository;
    private final Map<String, WorkflowActionHandler> handlers;
    private final ObjectMapper objectMapper;
    private final ExpressionParser expressionParser = new SpelExpressionParser();

    public WorkflowEngine(WorkflowRepository workflowRepository, List<WorkflowActionHandler> handlers, ObjectMapper objectMapper) {
        this.workflowRepository = workflowRepository;
        this.handlers = handlers.stream().collect(Collectors.toMap(WorkflowActionHandler::type, Function.identity()));
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public void evaluate(String objectName, RecordTrigger trigger, Map<String, Object> before, Map<String, Object> after, UUID recordId) {
        List<WorkflowEntity> workflows = activeWorkflows(objectName, trigger.name());
        for (WorkflowEntity workflow : workflows) {
            if (conditionMatches(workflow, before, after)) {
                WorkflowActionHandler.WorkflowExecutionContext context =
                        new WorkflowActionHandler.WorkflowExecutionContext(recordId, objectName, before == null ? Map.of() : before, after);
                workflow.getActions().stream()
                        .sorted(Comparator.comparingInt(WorkflowActionEntity::getExecutionOrder))
                        .forEach(action -> execute(action, context));
            }
        }
    }

    @Cacheable(cacheNames = "workflows", key = "T(com.codexcrm.platform.tenant.TenantContext).tenantId().toString() + ':' + #objectName + ':' + #trigger")
    public List<WorkflowEntity> activeWorkflows(String objectName, String trigger) {
        return workflowRepository.findByTenantIdAndObjectNameAndTriggerTypeAndActiveTrue(TenantContext.tenantId(), objectName, trigger);
    }

    private boolean conditionMatches(WorkflowEntity workflow, Map<String, Object> before, Map<String, Object> after) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setVariable("before", before == null ? Map.of() : before);
        context.setVariable("after", after == null ? Map.of() : after);
        Boolean result = expressionParser.parseExpression(workflow.getConditionExpression()).getValue(context, Boolean.class);
        return Boolean.TRUE.equals(result);
    }

    private void execute(WorkflowActionEntity action, WorkflowActionHandler.WorkflowExecutionContext context) {
        WorkflowActionHandler handler = handlers.get(action.getActionType());
        if (handler == null) {
            throw new BusinessException("WORKFLOW_ACTION_UNSUPPORTED", "Unsupported workflow action: " + action.getActionType());
        }
        handler.execute(context, read(action.getActionConfig()));
    }

    private Map<String, Object> read(String json) {
        try {
            return objectMapper.readValue(json, MAP);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("WORKFLOW_CONFIG_INVALID", exception.getMessage());
        }
    }
}
