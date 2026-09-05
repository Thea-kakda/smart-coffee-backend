package com.smartcoffee.common.security;

public final class PermissionCodes {
    private PermissionCodes() {
    }

    public static final String POS_ACCESS = "pos:access", ORDER_READ = "order:read", INVENTORY_READ = "inventory:read",
            INVENTORY_ADJUST = "inventory:adjust", AUDIT_READ = "audit:read";
}
