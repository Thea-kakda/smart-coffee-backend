package com.smartcoffee.common.security;

import com.smartcoffee.common.exception.UnauthorizedException;
import com.smartcoffee.modules.rbac.persistence.PermissionQueryRepository;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentActorProvider {
    private final PermissionQueryRepository permissions;

    public CurrentActorProvider(PermissionQueryRepository permissions) {
        this.permissions = permissions;
    }

    public CurrentActor require() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new UnauthorizedException("Authentication is required");
        }

        UUID id = UUID.fromString(authentication.getName());
        var stores = permissions.storeIds(id, Instant.now());
        var granted = new HashSet<String>();
        for (UUID store : stores) {
            granted.addAll(permissions.permissions(id, store, Instant.now()));
        }

        return new CurrentActor(
            id,
            "USER",
            Set.copyOf(granted),
            stores,
            permissions.global(id, Instant.now())
        );
    }
}

