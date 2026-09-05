package com.smartcoffee.modules.production.application;

import java.util.UUID;

public interface ProductionInventoryPort {
    void consumeForOrder(UUID orderId, UUID actorId);
}
