package com.codexcrm.platform.metadata;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ValidationRuleRepository extends JpaRepository<ValidationRuleEntity, UUID> {
    List<ValidationRuleEntity> findByTenantIdAndObject_IdAndActiveTrue(UUID tenantId, UUID objectId);
}
