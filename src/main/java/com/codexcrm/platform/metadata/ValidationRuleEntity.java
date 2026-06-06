package com.codexcrm.platform.metadata;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "validation_rules")
public class ValidationRuleEntity {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(nullable = false)
    private UUID tenantId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "object_id")
    private MetadataObjectEntity object;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String expression;
    @Column(nullable = false)
    private String errorMessage;
    @Column(nullable = false)
    private boolean active = true;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
