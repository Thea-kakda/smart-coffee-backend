package com.smartcoffee.modules.catalog.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "catalog", name = "store_products")
public class StoreProduct {
    @EmbeddedId
    private StoreProductId id;
    @Column(name = "station_code", length = 40)
    private String stationCode;
    @Column(name = "override_price", precision = 14, scale = 4)
    private BigDecimal overridePrice;
    @Column(nullable = false)
    private boolean available;
    @Column(name = "sold_out_until")
    private Instant soldOutUntil;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    @Column(nullable = false)
    private long version;

    protected StoreProduct() {
    }

    public UUID storeId() {
        return id.storeId();
    }

    public UUID productId() {
        return id.productId();
    }

    public String stationCode() {
        return stationCode;
    }

    public BigDecimal overridePrice() {
        return overridePrice;
    }

    public boolean available() {
        return available && (soldOutUntil == null || soldOutUntil.isBefore(Instant.now()));
    }

    public Instant soldOutUntil() {
        return soldOutUntil;
    }
}
