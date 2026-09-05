package com.smartcoffee.modules.inventory.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.common.security.*;
import com.smartcoffee.modules.inventory.application.InventoryQueryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/inventory")
public class InventoryController {
    private final InventoryQueryService service;
    private final CurrentActorProvider actor;
    private final PermissionEvaluator permissions;
    private final StoreAuthorizationService stores;

    public InventoryController(InventoryQueryService s, CurrentActorProvider a, PermissionEvaluator p,
            StoreAuthorizationService st) {
        service = s;
        actor = a;
        permissions = p;
        stores = st;
    }

    @GetMapping
    public ApiResponse<List<InventoryBalanceResponse>> list(@PathVariable UUID storeId) {
        var x = actor.require();
        permissions.require(x, PermissionCodes.INVENTORY_READ);
        stores.requireStore(x, storeId);
        return ApiResponse.ok(service.list(storeId), CorrelationContext.requestId());
    }
}
