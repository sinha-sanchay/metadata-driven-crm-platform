package com.codexcrm.platform.workflow;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowRepository extends JpaRepository<WorkflowEntity, UUID> {
    @EntityGraph(attributePaths = "actions")
    List<WorkflowEntity> findByTenantIdAndObjectNameAndTriggerTypeAndActiveTrue(UUID tenantId, String objectName, String triggerType);
}
