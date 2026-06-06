package com.codexcrm.platform.audit;

import com.codexcrm.platform.tenant.TenantContext;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void capture(String objectName, UUID recordId, String operation, String beforeJson, String afterJson, String correlationId) {
        AuditLogEntity audit = new AuditLogEntity();
        audit.setTenantId(TenantContext.tenantId());
        audit.setActorUserId(TenantContext.userIdOrNull());
        audit.setObjectName(objectName);
        audit.setRecordId(recordId);
        audit.setOperation(operation);
        audit.setBeforeValue(beforeJson);
        audit.setAfterValue(afterJson);
        audit.setCorrelationId(correlationId);
        auditLogRepository.save(audit);
    }
}
