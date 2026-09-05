package com.smartcoffee.modules.rbac.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "identity", name = "user_role_assignments")
public class UserRoleAssignment {
    @Id
    @Column(name = "assignment_id")
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "role_id", nullable = false)
    private UUID roleId;
    @Column(name = "store_id")
    private UUID storeId;
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected UserRoleAssignment() {
    }
}
