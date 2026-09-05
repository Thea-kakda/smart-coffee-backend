package com.smartcoffee.modules.production;

import org.junit.jupiter.api.*;

@Disabled("Enable with Spring Security integration base")
class ProductionAuthorizationIT {
    @Test
    void storeABaristaCannotReadStoreBQueue() {
        /* expect 403 */}
}
