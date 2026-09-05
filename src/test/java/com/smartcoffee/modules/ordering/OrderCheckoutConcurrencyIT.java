package com.smartcoffee.modules.ordering;

import org.junit.jupiter.api.*;

@Disabled("Enable with merged PostgreSQL Testcontainers base")
class OrderCheckoutConcurrencyIT {
    @Test
    void oneCartCreatesOneOrder() {
        /*
         * Run two committed checkout requests for one Cart. Assert one Order, one
         * Reservation, one Outbox event.
         */}
}
