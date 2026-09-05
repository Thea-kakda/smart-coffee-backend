package com.smartcoffee.modules.inventory.domain;

import com.smartcoffee.common.exception.ConflictException;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(schema = "inventory", name = "inventory_reservations")
public class InventoryReservation {
    @Id
    @Column(name = "reservation_id")
    private UUID id;
    @Column(name = "store_id", nullable = false)
    private UUID storeId;
    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "consumed_at")
    private Instant consumedAt;
    @Column(name = "released_at")
    private Instant releasedAt;
    @Column(name = "expired_at")
    private Instant expiredAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryReservationLine> lines = new ArrayList<>();

    protected InventoryReservation() {
    }

    public static InventoryReservation create(UUID store, UUID order, Instant expiry,
            List<InventoryReservationLine> lines) {
        var r = new InventoryReservation();
        r.id = UUID.randomUUID();
        r.storeId = store;
        r.orderId = order;
        r.status = ReservationStatus.ACTIVE;
        r.expiresAt = expiry;
        r.createdAt = Instant.now();
        r.updatedAt = r.createdAt;
        lines.forEach(x -> {
            x.attach(r);
            r.lines.add(x);
        });
        return r;
    }

    private void active() {
        if (status != ReservationStatus.ACTIVE)
            throw new ConflictException("RESERVATION_STATE_CONFLICT", "Reservation is not active");
    }

    public void consumed() {
        active();
        status = ReservationStatus.CONSUMED;
        consumedAt = updatedAt = Instant.now();
    }

    public void released() {
        active();
        status = ReservationStatus.RELEASED;
        releasedAt = updatedAt = Instant.now();
    }

    public void expired() {
        active();
        status = ReservationStatus.EXPIRED;
        expiredAt = updatedAt = Instant.now();
    }

    public UUID id() {
        return id;
    }

    public UUID storeId() {
        return storeId;
    }

    public UUID orderId() {
        return orderId;
    }

    public ReservationStatus status() {
        return status;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public List<InventoryReservationLine> lines() {
        return List.copyOf(lines);
    }
}
