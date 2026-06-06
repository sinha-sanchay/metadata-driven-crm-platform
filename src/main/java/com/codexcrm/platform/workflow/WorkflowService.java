package com.codexcrm.platform.workflow;

import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.tenant.TenantContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class WorkflowService {
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final WorkflowRepository workflowRepository;
    private final ObjectMapper objectMapper;

    public WorkflowService(WorkflowRepository workflowRepository, ObjectMapper objectMapper) {
        this.workflowRepository = workflowRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    @CacheEvict(cacheNames = "workflows", allEntries = true)
    public WorkflowDtos.WorkflowResponse create(WorkflowDtos.WorkflowRequest request) {
        WorkflowEntity workflow = new WorkflowEntity();
        workflow.setTenantId(TenantContext.tenantId());
        workflow.setObjectName(request.objectName());
        workflow.setName(request.name());
        workflow.setTriggerType(request.triggerType());
        workflow.setConditionExpression(request.conditionExpression());
        request.actions().forEach(action -> {
            WorkflowActionEntity entity = new WorkflowActionEntity();
            entity.setActionType(action.actionType());
            entity.setActionConfig(write(action.actionConfig() == null ? Map.of() : action.actionConfig()));
            entity.setExecutionOrder(action.executionOrder());
            workflow.addAction(entity);
        });
        return toResponse(workflowRepository.save(workflow));
    }

    WorkflowDtos.WorkflowResponse toResponse(WorkflowEntity workflow) {
        return new WorkflowDtos.WorkflowResponse(
                workflow.getId(),
                workflow.getObjectName(),
                workflow.getName(),
                workflow.getTriggerType(),
                workflow.getConditionExpression(),
                workflow.getActions().stream()
                        .sorted(Comparator.comparingInt(WorkflowActionEntity::getExecutionOrder))
                        .map(action -> new WorkflowDtos.ActionRequest(action.getActionType(), read(action.getActionConfig()), action.getExecutionOrder()))
                        .toList());
    }

    private String write(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("WORKFLOW_CONFIG_INVALID", exception.getMessage());
        }
    }

    private Map<String, Object> read(String json) {
        try {
            return objectMapper.readValue(json, MAP);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("WORKFLOW_CONFIG_INVALID", exception.getMessage());
        }
    }
}
