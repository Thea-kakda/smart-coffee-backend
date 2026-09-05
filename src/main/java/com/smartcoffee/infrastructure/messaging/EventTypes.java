package com.smartcoffee.infrastructure.messaging;

public final class EventTypes {
    private EventTypes() {
    }

    public static final String ORDER_PLACED = "OrderPlaced", PAYMENT_COMPLETED = "PaymentCompleted",
            INVENTORY_RESERVED = "InventoryReserved", ORDER_READY = "OrderReady";
}
