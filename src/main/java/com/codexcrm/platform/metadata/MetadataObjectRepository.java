package com.codexcrm.platform.metadata;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetadataObjectRepository extends JpaRepository<MetadataObjectEntity, UUID> {
    @EntityGraph(attributePaths = "fields")
    Optional<MetadataObjectEntity> findByTenantIdAndObjectNameAndActiveTrue(UUID tenantId, String objectName);

    List<MetadataObjectEntity> findByTenantIdAndObjectNameOrderByVersionDesc(UUID tenantId, String objectName);

    List<MetadataObjectEntity> findByTenantIdAndActiveTrueOrderByObjectName(UUID tenantId);
}
