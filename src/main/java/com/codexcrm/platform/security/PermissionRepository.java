package com.codexcrm.platform.security;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<PermissionEntity, UUID> {
    List<PermissionEntity> findByTenantIdAndRoleIdIn(UUID tenantId, List<UUID> roleIds);
}
