package com.codexcrm.platform.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "user_roles")
@IdClass(UserRoleEntity.Key.class)
public class UserRoleEntity {
    @Id
    @Column(nullable = false)
    private UUID tenantId;
    @Id
    @Column(nullable = false)
    private UUID userId;
    @Id
    @Column(nullable = false)
    private UUID roleId;

    public UUID getRoleId() {
        return roleId;
    }

    public static class Key implements Serializable {
        private UUID tenantId;
        private UUID userId;
        private UUID roleId;

        public Key() {
        }

        public Key(UUID tenantId, UUID userId, UUID roleId) {
            this.tenantId = tenantId;
            this.userId = userId;
            this.roleId = roleId;
        }
    }
}
