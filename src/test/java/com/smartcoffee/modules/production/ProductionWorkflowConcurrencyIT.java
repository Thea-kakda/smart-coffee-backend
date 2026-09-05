package com.smartcoffee.modules.production;

import org.junit.jupiter.api.*;

@Disabled("Enable with PostgreSQL Testcontainers")
class ProductionWorkflowConcurrencyIT {
    @Test
    void duplicateStartConsumesInventoryOnce() {
        /*
         * Two start requests for one item. Assert one PREPARING transition, one
         * Reservation consumption, one Stock Ledger.
         */}

    @Test
    void allStationsReadyMarksOrderReadyOnce() {
        /*
         * Complete Barista, Kitchen and Bakery concurrently. Assert one Order READY
         * transition.
         */}
}
