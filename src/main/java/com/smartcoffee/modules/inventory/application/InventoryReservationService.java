package com.smartcoffee.modules.inventory.application;

import com.smartcoffee.common.exception.ConflictException;
import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.inventory.domain.InventoryBalanceId;
import com.smartcoffee.modules.inventory.domain.InventoryReservation;
import com.smartcoffee.modules.inventory.domain.InventoryReservationLine;
import com.smartcoffee.modules.inventory.domain.StockTransaction;
import com.smartcoffee.modules.inventory.domain.StockTransactionLine;
import com.smartcoffee.modules.inventory.domain.StockTransactionType;

import com.smartcoffee.modules.inventory.persistence.InventoryBalanceRepository;
import com.smartcoffee.modules.inventory.persistence.InventoryReservationRepository;
import com.smartcoffee.modules.inventory.persistence.StockTransactionRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
// import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryReservationService {
    private final InventoryBalanceRepository balances;
    private final InventoryReservationRepository reservations;
    private final StockTransactionRepository ledger;

    public InventoryReservationService(InventoryBalanceRepository b, InventoryReservationRepository r,
            StockTransactionRepository l) {
        balances = b;
        reservations = r;
        ledger = l;
    }

    @Transactional
    public UUID reserve(UUID store, UUID order, Map<UUID, BigDecimal> demand, Duration ttl) {
        if (reservations.findByOrderId(order).isPresent())
            return reservations.findByOrderId(order).orElseThrow().id();
        List<InventoryReservationLine> lines = new ArrayList<>();
        demand.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> {
            if (balances.reserve(store, e.getKey(), e.getValue()) != 1)
                throw new ConflictException("INSUFFICIENT_STOCK", "Insufficient ingredient stock");
            lines.add(new InventoryReservationLine(e.getKey(), e.getValue()));
        });
        return reservations.save(InventoryReservation.create(store, order, Instant.now().plus(ttl), lines)).id();
    }

    @Transactional
    public void release(UUID reservationId) {
        var r = reservations.lock(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        r.lines().stream().sorted(Comparator.comparing(InventoryReservationLine::ingredientId)).forEach(l -> {
            if (balances.release(r.storeId(), l.ingredientId(), l.quantityReserved()) != 1)
                throw new ConflictException("INVENTORY_BALANCE_CONFLICT", "Unable to release stock");
        });
        r.released();
    }

    @Transactional
    public void consume(UUID reservationId, UUID actor) {
        var r = reservations.lock(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        List<StockTransactionLine> entries = new ArrayList<>();
        for (var l : r.lines().stream().sorted(Comparator.comparing(InventoryReservationLine::ingredientId)).toList()) {
            var before = balances.findById(new InventoryBalanceId(r.storeId(), l.ingredientId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Balance not found")).currentStock();
            if (balances.consume(r.storeId(), l.ingredientId(), l.quantityReserved()) != 1)
                throw new ConflictException("INVENTORY_BALANCE_CONFLICT", "Unable to consume stock");
            l.consume();
            entries.add(new StockTransactionLine(l.ingredientId(), l.quantityReserved().negate(), null, before,
                    before.subtract(l.quantityReserved())));
        }
        r.consumed();
        ledger.save(StockTransaction.create(r.storeId(), StockTransactionType.SALE_CONSUMPTION, "ORDER", r.orderId(),
                actor, entries));
    }

    @Transactional
    public void expire(UUID id) {
        var r = reservations.lock(id).orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (r.expiresAt().isAfter(Instant.now()))
            return;
        r.lines().stream().sorted(Comparator.comparing(InventoryReservationLine::ingredientId)).forEach(l -> {
            if (balances.release(r.storeId(), l.ingredientId(), l.quantityReserved()) != 1)
                throw new ConflictException("INVENTORY_BALANCE_CONFLICT", "Unable to expire reservation");
        });
        r.expired();
    }
}
