package com.codexcrm.platform.audit;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(nullable = false)
    private UUID tenantId;
    private UUID actorUserId;
    @Column(nullable = false)
    private String objectName;
    private UUID recordId;
    @Column(nullable = false)
    private String operation;
    @JdbcTypeCode(SqlTypes.JSON)
    private String beforeValue;
    @JdbcTypeCode(SqlTypes.JSON)
    private String afterValue;
    private String correlationId;
    private Instant createdAt = Instant.now();

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setActorUserId(UUID actorUserId) {
        this.actorUserId = actorUserId;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public void setRecordId(UUID recordId) {
        this.recordId = recordId;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public void setBeforeValue(String beforeValue) {
        this.beforeValue = beforeValue;
    }

    public void setAfterValue(String afterValue) {
        this.afterValue = afterValue;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
}
