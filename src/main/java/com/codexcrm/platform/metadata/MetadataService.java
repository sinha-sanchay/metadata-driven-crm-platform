package com.codexcrm.platform.metadata;

import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.tenant.TenantContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class MetadataService {
    private final MetadataObjectRepository objectRepository;
    private final ValidationRuleRepository validationRuleRepository;
    private final MetadataMapper mapper;

    public MetadataService(
            MetadataObjectRepository objectRepository,
            ValidationRuleRepository validationRuleRepository,
            MetadataMapper mapper
    ) {
        this.objectRepository = objectRepository;
        this.validationRuleRepository = validationRuleRepository;
        this.mapper = mapper;
    }

    @Transactional
    @CacheEvict(cacheNames = "metadata", allEntries = true)
    public MetadataDtos.ObjectDefinition createObject(MetadataDtos.ObjectRequest request) {
        UUID tenantId = TenantContext.tenantId();
        if (objectRepository.findByTenantIdAndObjectNameAndActiveTrue(tenantId, request.objectName()).isPresent()) {
            throw new BusinessException("OBJECT_ALREADY_EXISTS", "Active object already exists: " + request.objectName());
        }

        MetadataObjectEntity object = new MetadataObjectEntity();
        object.setTenantId(tenantId);
        object.setObjectName(request.objectName());
        object.setLabel(request.label());
        object.setDescription(request.description());
        object.setVersion(1);
        object.setCreatedBy(TenantContext.userIdOrNull());
        request.fields().forEach(field -> object.addField(mapper.toField(field)));
        return toDefinition(objectRepository.save(object));
    }

    @Transactional
    @CacheEvict(cacheNames = "metadata", allEntries = true)
    public MetadataDtos.ObjectDefinition addField(String objectName, MetadataDtos.FieldRequest request) {
        UUID tenantId = TenantContext.tenantId();
        MetadataObjectEntity current = loadActiveEntity(tenantId, objectName);
        current.setActive(false);

        MetadataObjectEntity next = new MetadataObjectEntity();
        next.setTenantId(tenantId);
        next.setObjectName(current.getObjectName());
        next.setLabel(current.getLabel());
        next.setDescription(current.getDescription());
        next.setVersion(current.getVersion() + 1);
        next.setCreatedBy(TenantContext.userIdOrNull());
        current.getFields().stream()
                .sorted(Comparator.comparing(MetadataFieldEntity::getFieldName))
                .forEach(existing -> next.addField(copyField(existing)));
        next.addField(mapper.toField(request));
        objectRepository.save(current);
        return toDefinition(objectRepository.save(next));
    }

    @Transactional
    @CacheEvict(cacheNames = "metadata", allEntries = true)
    public MetadataDtos.ValidationRuleDefinition addValidationRule(String objectName, MetadataDtos.ValidationRuleRequest request) {
        UUID tenantId = TenantContext.tenantId();
        MetadataObjectEntity object = loadActiveEntity(tenantId, objectName);
        ValidationRuleEntity rule = new ValidationRuleEntity();
        rule.setTenantId(tenantId);
        rule.setObject(object);
        rule.setName(request.name());
        rule.setExpression(request.expression());
        rule.setErrorMessage(request.errorMessage());
        ValidationRuleEntity saved = validationRuleRepository.save(rule);
        return new MetadataDtos.ValidationRuleDefinition(saved.getId(), saved.getName(), saved.getExpression(), saved.getErrorMessage());
    }

    @Transactional(readOnly = true)
    public List<MetadataDtos.ObjectDefinition> listObjects() {
        UUID tenantId = TenantContext.tenantId();
        return objectRepository.findByTenantIdAndActiveTrueOrderByObjectName(tenantId).stream()
                .map(this::toDefinition)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "metadata", key = "T(com.codexcrm.platform.tenant.TenantContext).tenantId().toString() + ':' + #objectName")
    public MetadataDtos.ObjectDefinition getActiveDefinition(String objectName) {
        return toDefinition(loadActiveEntity(TenantContext.tenantId(), objectName));
    }

    private MetadataObjectEntity loadActiveEntity(UUID tenantId, String objectName) {
        return objectRepository.findByTenantIdAndObjectNameAndActiveTrue(tenantId, objectName)
                .orElseThrow(() -> new BusinessException("OBJECT_NOT_FOUND", "Object not found: " + objectName));
    }

    private MetadataDtos.ObjectDefinition toDefinition(MetadataObjectEntity object) {
        List<MetadataDtos.ValidationRuleDefinition> rules = validationRuleRepository
                .findByTenantIdAndObject_IdAndActiveTrue(object.getTenantId(), object.getId()).stream()
                .map(rule -> new MetadataDtos.ValidationRuleDefinition(rule.getId(), rule.getName(), rule.getExpression(), rule.getErrorMessage()))
                .toList();
        return new MetadataDtos.ObjectDefinition(
                object.getId(),
                object.getObjectName(),
                object.getLabel(),
                object.getDescription(),
                object.getVersion(),
                object.getFields().stream()
                        .sorted(Comparator.comparing(MetadataFieldEntity::getFieldName))
                        .map(mapper::toDefinition)
                        .toList(),
                rules);
    }

    private MetadataFieldEntity copyField(MetadataFieldEntity existing) {
        MetadataFieldEntity copy = new MetadataFieldEntity();
        copy.setFieldName(existing.getFieldName());
        copy.setLabel(existing.getLabel());
        copy.setFieldType(existing.getFieldType());
        copy.setRequired(existing.isRequired());
        copy.setIndexed(existing.isIndexed());
        copy.setUniqueValue(existing.isUniqueValue());
        copy.setMaxLength(existing.getMaxLength());
        copy.setPrecisionValue(existing.getPrecisionValue());
        copy.setScaleValue(existing.getScaleValue());
        copy.setEnumValues(existing.getEnumValues());
        copy.setDefaultValue(existing.getDefaultValue());
        return copy;
    }
}
