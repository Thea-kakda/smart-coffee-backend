package com.smartcoffee.modules.production.application;

import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.inventory.application.InventoryReservationService;
import com.smartcoffee.modules.inventory.persistence.InventoryReservationRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class JpaProductionInventoryAdapter implements ProductionInventoryPort {
    private final InventoryReservationRepository reservations;
    private final InventoryReservationService inventory;

    public JpaProductionInventoryAdapter(InventoryReservationRepository r, InventoryReservationService i) {
        reservations = r;
        inventory = i;
    }

    public void consumeForOrder(UUID order, UUID actor) {
        var r = reservations.findByOrderId(order)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory reservation not found"));
        inventory.consume(r.id(), actor);
    }
}
