package com.smartcoffee.modules.ordering;

import org.junit.jupiter.api.*;

@Disabled("Enable with merged Spring integration test base")
class OrderCheckoutRollbackIT {
    @Test
    void insufficientInventoryRollsBackOrderAndCart() {
        /*
         * Assert no Order, Cart ACTIVE, no Reservation, no Outbox event, Idempotency
         * not completed.
         */}
}
