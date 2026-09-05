package com.smartcoffee.modules.ordering.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.common.security.CurrentActorProvider;
import com.smartcoffee.modules.cart.application.CurrentCustomerResolver;
import com.smartcoffee.modules.ordering.application.*;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderCheckoutService checkout;
    private final OrderQueryService queries;
    private final CurrentActorProvider actor;
    private final CurrentCustomerResolver customers;

    public OrderController(OrderCheckoutService c, OrderQueryService q, CurrentActorProvider a,
            CurrentCustomerResolver cu) {
        checkout = c;
        queries = q;
        actor = a;
        customers = cu;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> create(@RequestHeader("Idempotency-Key") UUID key,
            @Valid @RequestBody CreateOrderRequest req) {
        var r = checkout.checkout(actor.require().userId(), key, req);
        return ResponseEntity.status(201).body(ApiResponse.ok(r, CorrelationContext.requestId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> get(@PathVariable UUID id) {
        UUID user = actor.require().userId();
        return ApiResponse.ok(queries.get(customers.customerId(user), id), CorrelationContext.requestId());
    }
}
