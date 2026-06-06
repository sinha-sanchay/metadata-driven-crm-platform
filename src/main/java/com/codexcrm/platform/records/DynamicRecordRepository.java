package com.codexcrm.platform.records;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DynamicRecordRepository extends JpaRepository<DynamicRecordEntity, UUID> {
    Page<DynamicRecordEntity> findByTenantIdAndObjectNameAndDeletedFalse(UUID tenantId, String objectName, Pageable pageable);

    Optional<DynamicRecordEntity> findByTenantIdAndObjectNameAndIdAndDeletedFalse(UUID tenantId, String objectName, UUID id);
}
