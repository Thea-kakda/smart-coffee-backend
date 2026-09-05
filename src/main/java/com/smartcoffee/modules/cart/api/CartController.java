package com.smartcoffee.modules.cart.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.common.security.CurrentActorProvider;
import com.smartcoffee.modules.cart.application.CartService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    private final CartService service;
    private final CurrentActorProvider actor;

    public CartController(CartService s, CurrentActorProvider a) {
        service = s;
        actor = a;
    }

    @GetMapping("/current")
    public ApiResponse<CartResponse> current(@RequestParam UUID storeId) {
        return ApiResponse.ok(service.current(actor.require().userId(), storeId), CorrelationContext.requestId());
    }

    @PostMapping("/current/items")
    public ApiResponse<CartResponse> add(@Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.ok(service.add(actor.require().userId(), request), CorrelationContext.requestId());
    }

    @PatchMapping("/{cartId}/items/{itemId}")
    public ApiResponse<CartResponse> quantity(@PathVariable UUID cartId, @PathVariable UUID itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ApiResponse.ok(service.updateQuantity(actor.require().userId(), cartId, itemId, request.quantity()),
                CorrelationContext.requestId());
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public ApiResponse<CartResponse> remove(@PathVariable UUID cartId, @PathVariable UUID itemId) {
        return ApiResponse.ok(service.remove(actor.require().userId(), cartId, itemId), CorrelationContext.requestId());
    }

    @DeleteMapping("/{cartId}/items")
    public ApiResponse<CartResponse> clear(@PathVariable UUID cartId) {
        return ApiResponse.ok(service.clear(actor.require().userId(), cartId), CorrelationContext.requestId());
    }
}
