package com.smartcoffee.modules.payment.application;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentOrderPort {
    OrderPaymentView loadOwned(UUID orderId, UUID userId);

    void confirm(UUID orderId, UUID actorId);

    void expire(UUID orderId);

    record OrderPaymentView(UUID orderId, UUID storeId, UUID customerId, String currency, BigDecimal total,
            String status, String orderNumber) {
    }
}
