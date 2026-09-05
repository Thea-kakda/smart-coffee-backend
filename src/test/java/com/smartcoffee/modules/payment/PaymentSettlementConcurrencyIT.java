package com.smartcoffee.modules.payment;

import org.junit.jupiter.api.*;

@Disabled("Enable with PostgreSQL Testcontainers")
class PaymentSettlementConcurrencyIT {
    @Test
    void cashAndKhqrCannotBothSettleOneOrder() {
        /* Assert one PAID row, one Order confirmation, one Receipt. */}
}
