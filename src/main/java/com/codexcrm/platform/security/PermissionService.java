package com.codexcrm.platform.security;

import com.codexcrm.platform.tenant.TenantContext;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PermissionService {
    private final UserRoleRepository userRoleRepository;
    private final PermissionRepository permissionRepository;

    public PermissionService(UserRoleRepository userRoleRepository, PermissionRepository permissionRepository) {
        this.userRoleRepository = userRoleRepository;
        this.permissionRepository = permissionRepository;
    }

    public void require(String objectName, String action) {
        if (!hasPermission(objectName, action)) {
            throw new AccessDeniedException("Missing permission " + action + " on " + objectName);
        }
    }

    public boolean hasPermission(String objectName, String action) {
        UUID tenantId = TenantContext.tenantId();
        UUID userId = resolveUserId();
        if (userId == null) {
            return hasJwtScope(action);
        }
        return loadPermissions(tenantId, userId).stream().anyMatch(permission ->
                matches(permission.objectName(), objectName) && matches(permission.action(), action));
    }

    @Cacheable(cacheNames = "permissions", key = "#tenantId.toString() + ':' + #userId.toString()")
    public Set<PermissionGrant> loadPermissions(UUID tenantId, UUID userId) {
        List<UUID> roleIds = userRoleRepository.findByTenantIdAndUserId(tenantId, userId).stream()
                .map(UserRoleEntity::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return Set.of();
        }
        return permissionRepository.findByTenantIdAndRoleIdIn(tenantId, roleIds).stream()
                .map(permission -> new PermissionGrant(permission.getObjectName(), permission.getAction(), permission.getFieldName()))
                .collect(Collectors.toSet());
    }

    private UUID resolveUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return TenantContext.userIdOrNull();
        }
        String claim = jwt.getClaimAsString("user_id");
        return claim == null ? TenantContext.userIdOrNull() : UUID.fromString(claim);
    }

    private boolean hasJwtScope(String action) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("SCOPE_crm." + action.toLowerCase()));
    }

    private boolean matches(String grant, String requested) {
        return "*".equals(grant) || grant.equalsIgnoreCase(requested);
    }

    public record PermissionGrant(String objectName, String action, String fieldName) {
    }
}
