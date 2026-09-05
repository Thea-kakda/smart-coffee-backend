package com.smartcoffee.modules.ordering.application;

import com.smartcoffee.modules.ordering.api.*;
import com.smartcoffee.modules.ordering.domain.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderResponse response(Order o, boolean replay) {
        return new OrderResponse(o.id(), o.number(), o.status().name(), o.paymentStatus().name(), o.currency(),
                o.subtotal(), o.discount(), o.tax(), o.deliveryFee(), o.rounding(), o.total(), o.totalQuantity(),
                o.orderedAt(),
                o.items().stream()
                        .map(i -> new OrderItemResponse(i.id(), i.productId(), i.productName(), i.quantity(),
                                i.lineTotal(),
                                i.customizations().stream().map(x -> x.groupName() + ": " + x.optionName()).toList()))
                        .toList(),
                replay);
    }
}
