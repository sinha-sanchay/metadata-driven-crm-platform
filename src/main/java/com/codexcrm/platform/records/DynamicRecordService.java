package com.codexcrm.platform.records;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codexcrm.platform.audit.AuditService;
import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.metadata.MetadataDtos;
import com.codexcrm.platform.metadata.MetadataService;
import com.codexcrm.platform.security.PermissionService;
import com.codexcrm.platform.tenant.TenantContext;
import com.codexcrm.platform.workflow.WorkflowEngine;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class DynamicRecordService {
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final DynamicRecordRepository recordRepository;
    private final MetadataService metadataService;
    private final ValidationEngine validationEngine;
    private final AuditService auditService;
    private final WorkflowEngine workflowEngine;
    private final PermissionService permissionService;
    private final java.util.Optional<com.codexcrm.platform.events.DomainEventPublisher> domainEventPublisher;
    private final ObjectMapper objectMapper;

    public DynamicRecordService(
            DynamicRecordRepository recordRepository,
            MetadataService metadataService,
            ValidationEngine validationEngine,
            AuditService auditService,
            WorkflowEngine workflowEngine,
            PermissionService permissionService,
            java.util.Optional<com.codexcrm.platform.events.DomainEventPublisher> domainEventPublisher,
            ObjectMapper objectMapper
    ) {
        this.recordRepository = recordRepository;
        this.metadataService = metadataService;
        this.validationEngine = validationEngine;
        this.auditService = auditService;
        this.workflowEngine = workflowEngine;
        this.permissionService = permissionService;
        this.domainEventPublisher = domainEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public RecordDtos.RecordResponse create(String objectName, RecordDtos.RecordRequest request) {
        permissionService.require(objectName, "CREATE");
        MetadataDtos.ObjectDefinition definition = metadataService.getActiveDefinition(objectName);
        Map<String, Object> fields = new LinkedHashMap<>(request.fields());
        validationEngine.validate(definition, fields);

        DynamicRecordEntity entity = new DynamicRecordEntity();
        entity.setTenantId(TenantContext.tenantId());
        entity.setObjectName(objectName);
        entity.setMetadataVersion(definition.version());
        entity.setRecordData(write(fields));
        entity.setCreatedBy(TenantContext.userIdOrNull());
        entity.setUpdatedBy(TenantContext.userIdOrNull());
        DynamicRecordEntity saved = recordRepository.save(entity);
        auditService.capture(objectName, saved.getId(), "CREATE", null, saved.getRecordData(), null);
        domainEventPublisher.ifPresent(pub -> pub.publishRecordEvent("RecordCreatedEvent", objectName, saved.getId(), fields));
        workflowEngine.evaluate(objectName, RecordTrigger.RECORD_CREATED, null, fields, saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<RecordDtos.RecordResponse> list(String objectName, Pageable pageable) {
        permissionService.require(objectName, "READ");
        return recordRepository.findByTenantIdAndObjectNameAndDeletedFalse(TenantContext.tenantId(), objectName, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public RecordDtos.RecordResponse update(String objectName, UUID id, RecordDtos.RecordRequest request) {
        permissionService.require(objectName, "UPDATE");
        MetadataDtos.ObjectDefinition definition = metadataService.getActiveDefinition(objectName);
        DynamicRecordEntity entity = load(objectName, id);
        Map<String, Object> before = read(entity.getRecordData());
        Map<String, Object> after = new LinkedHashMap<>(before);
        after.putAll(request.fields());
        validationEngine.validate(definition, after);
        String beforeJson = entity.getRecordData();
        entity.setMetadataVersion(definition.version());
        entity.setRecordData(write(after));
        entity.touch(TenantContext.userIdOrNull());
        DynamicRecordEntity saved = recordRepository.save(entity);
        auditService.capture(objectName, saved.getId(), "UPDATE", beforeJson, saved.getRecordData(), null);
        domainEventPublisher.ifPresent(pub -> pub.publishRecordEvent("RecordUpdatedEvent", objectName, saved.getId(), after));
        workflowEngine.evaluate(objectName, RecordTrigger.RECORD_UPDATED, before, after, saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void delete(String objectName, UUID id) {
        permissionService.require(objectName, "DELETE");
        DynamicRecordEntity entity = load(objectName, id);
        String beforeJson = entity.getRecordData();
        entity.setDeleted(true);
        entity.touch(TenantContext.userIdOrNull());
        recordRepository.save(entity);
        auditService.capture(objectName, id, "DELETE", beforeJson, null, null);
        domainEventPublisher.ifPresent(pub -> pub.publishRecordEvent("RecordDeletedEvent", objectName, id, Map.of("id", id.toString())));
        workflowEngine.evaluate(objectName, RecordTrigger.RECORD_DELETED, read(beforeJson), Map.of(), id);
    }

    private DynamicRecordEntity load(String objectName, UUID id) {
        return recordRepository.findByTenantIdAndObjectNameAndIdAndDeletedFalse(TenantContext.tenantId(), objectName, id)
                .orElseThrow(() -> new BusinessException("RECORD_NOT_FOUND", "Record not found: " + id));
    }

    private RecordDtos.RecordResponse toResponse(DynamicRecordEntity entity) {
        return new RecordDtos.RecordResponse(
                entity.getId(),
                entity.getObjectName(),
                entity.getMetadataVersion(),
                read(entity.getRecordData()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private String write(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("JSON_SERIALIZATION_FAILED", exception.getMessage());
        }
    }

    private Map<String, Object> read(String json) {
        try {
            return objectMapper.readValue(json, MAP);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("JSON_DESERIALIZATION_FAILED", exception.getMessage());
        }
    }
}
