package com.codexcrm.platform.config;

import java.util.Set;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import com.codexcrm.platform.security.PermissionRepository;
import com.codexcrm.platform.security.PermissionService;
import com.codexcrm.platform.security.UserRoleRepository;

@Configuration
@Profile("local")
public class LocalPermissionConfig {

    @Bean
    @Primary
    PermissionService localPermissionService(UserRoleRepository userRoleRepository, PermissionRepository permissionRepository) {
        return new PermissionService(userRoleRepository, permissionRepository) {
            @Override
            public void require(String objectName, String action) {
            }

            @Override
            public boolean hasPermission(String objectName, String action) {
                return true;
            }

            @Override
            public Set<PermissionGrant> loadPermissions(UUID tenantId, UUID userId) {
                return Set.of();
            }
        };
    }
}
