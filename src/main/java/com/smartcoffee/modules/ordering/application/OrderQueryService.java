package com.smartcoffee.modules.ordering.application;

import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.ordering.api.*;
import com.smartcoffee.modules.ordering.persistence.OrderRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {
    private final OrderRepository orders;
    private final OrderMapper mapper;

    public OrderQueryService(OrderRepository o, OrderMapper m) {
        orders = o;
        mapper = m;
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID customer, UUID id) {
        return mapper.response(orders.findByIdAndCustomerId(id, customer)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found")), false);
    }
}
