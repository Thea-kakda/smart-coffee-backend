package com.smartcoffee.modules.payment;

import org.junit.jupiter.api.*;

@Disabled("Enable with merged integration base")
class PaymentFailureIT {
    @Test
    void failedAttemptKeepsOrderAwaitingPaymentAndReservationActive() {
        /* Then expire window and assert Order cancelled and Reservation released. */}
}
