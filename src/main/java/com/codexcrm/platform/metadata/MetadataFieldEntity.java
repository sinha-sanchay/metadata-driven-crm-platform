package com.codexcrm.platform.metadata;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "metadata_fields")
public class MetadataFieldEntity {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(nullable = false)
    private UUID tenantId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "object_id")
    private MetadataObjectEntity object;
    @Column(nullable = false)
    private String fieldName;
    @Column(nullable = false)
    private String label;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldType fieldType;
    @Column(nullable = false)
    private boolean required;
    @Column(nullable = false)
    private boolean indexed;
    @Column(nullable = false)
    private boolean uniqueValue;
    private Integer maxLength;
    private Integer precisionValue;
    private Integer scaleValue;
    @JdbcTypeCode(SqlTypes.JSON)
    private String enumValues;
    @JdbcTypeCode(SqlTypes.JSON)
    private String defaultValue;
    private Instant createdAt = Instant.now();

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public MetadataObjectEntity getObject() {
        return object;
    }

    public void setObject(MetadataObjectEntity object) {
        this.object = object;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public FieldType getFieldType() {
        return fieldType;
    }

    public void setFieldType(FieldType fieldType) {
        this.fieldType = fieldType;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public boolean isIndexed() {
        return indexed;
    }

    public void setIndexed(boolean indexed) {
        this.indexed = indexed;
    }

    public boolean isUniqueValue() {
        return uniqueValue;
    }

    public void setUniqueValue(boolean uniqueValue) {
        this.uniqueValue = uniqueValue;
    }

    public Integer getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }

    public Integer getPrecisionValue() {
        return precisionValue;
    }

    public void setPrecisionValue(Integer precisionValue) {
        this.precisionValue = precisionValue;
    }

    public Integer getScaleValue() {
        return scaleValue;
    }

    public void setScaleValue(Integer scaleValue) {
        this.scaleValue = scaleValue;
    }

    public String getEnumValues() {
        return enumValues;
    }

    public void setEnumValues(String enumValues) {
        this.enumValues = enumValues;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
}
