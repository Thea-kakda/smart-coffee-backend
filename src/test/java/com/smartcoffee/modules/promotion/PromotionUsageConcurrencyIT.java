package com.smartcoffee.modules.promotion;

import org.junit.jupiter.api.*;

@Disabled("Enable with PostgreSQL Testcontainers")
class PromotionUsageConcurrencyIT {
    @Test
    void finalPromotionUsageAllowsOneWinner() {
        /* usage_limit=1, two reservations, assert one winner and usage_count=1 */}
}
