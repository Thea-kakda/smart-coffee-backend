package com.smartcoffee.modules.inventory.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(schema = "inventory", name = "stock_transactions")
public class StockTransaction {
    @Id
    @Column(name = "stock_transaction_id")
    private UUID id;
    @Column(name = "transaction_number", nullable = false, unique = true)
    private String number;
    @Column(name = "store_id", nullable = false)
    private UUID storeId;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private StockTransactionType type;
    @Column(name = "reference_type")
    private String referenceType;
    @Column(name = "reference_id")
    private UUID referenceId;
    @Column(name = "recorded_by_user_id")
    private UUID actorId;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL)
    private List<StockTransactionLine> lines = new ArrayList<>();

    protected StockTransaction() {
    }

    public static StockTransaction create(UUID store, StockTransactionType type, String refType, UUID ref, UUID actor,
            List<StockTransactionLine> lines) {
        var t = new StockTransaction();
        t.id = UUID.randomUUID();
        t.number = "STK-" + t.id;
        t.storeId = store;
        t.type = type;
        t.referenceType = refType;
        t.referenceId = ref;
        t.actorId = actor;
        t.occurredAt = Instant.now();
        t.createdAt = t.occurredAt;
        lines.forEach(x -> {
            x.attach(t);
            t.lines.add(x);
        });
        return t;
    }
}
