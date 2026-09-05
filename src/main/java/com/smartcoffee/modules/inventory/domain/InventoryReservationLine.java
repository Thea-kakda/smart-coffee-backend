package com.smartcoffee.modules.inventory.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "inventory", name = "inventory_reservation_lines", uniqueConstraints = @UniqueConstraint(columnNames = {
        "reservation_id", "ingredient_id" }))
public class InventoryReservationLine {
    @Id
    @Column(name = "reservation_line_id")
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private InventoryReservation reservation;
    @Column(name = "ingredient_id", nullable = false)
    private UUID ingredientId;
    @Column(name = "quantity_reserved", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityReserved;
    @Column(name = "quantity_consumed", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityConsumed;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected InventoryReservationLine() {
    }

    public InventoryReservationLine(UUID ingredient, BigDecimal quantity) {
        id = UUID.randomUUID();
        ingredientId = ingredient;
        quantityReserved = quantity;
        quantityConsumed = BigDecimal.ZERO;
        createdAt = Instant.now();
    }

    void attach(InventoryReservation r) {
        reservation = r;
    }

    public UUID ingredientId() {
        return ingredientId;
    }

    public BigDecimal quantityReserved() {
        return quantityReserved;
    }

    public void consume() {
        quantityConsumed = quantityReserved;
    }
}
