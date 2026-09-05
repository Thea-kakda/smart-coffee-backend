package com.smartcoffee.modules.payment.application;

import com.smartcoffee.common.exception.*;
import com.smartcoffee.modules.cart.application.CurrentCustomerResolver;
import com.smartcoffee.modules.ordering.persistence.OrderRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaPaymentOrderAdapter implements PaymentOrderPort {
    private final OrderRepository orders;
    private final CurrentCustomerResolver customers;

    public JpaPaymentOrderAdapter(OrderRepository o, CurrentCustomerResolver c) {
        orders = o;
        customers = c;
    }
    

    @Transactional(readOnly = true)
    public OrderPaymentView loadOwned(UUID id, UUID user) {
        UUID customer = customers.customerId(user);
        var o = orders.findByIdAndCustomerId(id, customer)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return new OrderPaymentView(o.id(), o.storeId(), o.customerId(), o.currency(), o.total(), o.status().name(),
                o.number());
    }

    @Transactional
    public void confirm(UUID id, UUID actor) {
        var o = orders.lock(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        o.paymentCompleted(actor);
    }

    @Transactional
    public void expire(UUID id) {
        orders.lock(id).ifPresent(o -> o.paymentExpired(null));
 
    }
}
