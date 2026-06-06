package com.codexcrm.platform.tenant;

import com.codexcrm.platform.common.BusinessException;

import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<UUID> TENANT = new ThreadLocal<>();
    private static final ThreadLocal<UUID> USER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(UUID tenantId) {
        TENANT.set(tenantId);
    }

    public static UUID tenantId() {
        UUID tenantId = TENANT.get();
        if (tenantId == null) {
            throw new BusinessException("TENANT_REQUIRED", "Tenant context is required");
        }
        return tenantId;
    }

    public static void setUserId(UUID userId) {
        USER.set(userId);
    }

    public static UUID userIdOrNull() {
        return USER.get();
    }

    public static void clear() {
        TENANT.remove();
        USER.remove();
    }
}
