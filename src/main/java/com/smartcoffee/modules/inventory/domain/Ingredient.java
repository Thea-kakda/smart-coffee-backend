package com.smartcoffee.modules.inventory.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "inventory", name = "ingredients")
public class Ingredient {
    @Id
    @Column(name = "ingredient_id")
    private UUID id;
    @Column(name = "ingredient_code", nullable = false, unique = true, length = 50)
    private String code;
    @Column(name = "ingredient_name", nullable = false, length = 150)
    private String name;
    @Column(name = "base_unit_id", nullable = false)
    private UUID baseUnitId;
    @Column(name = "standard_cost", nullable = false, precision = 14, scale = 4)
    private BigDecimal standardCost;
    @Column(name = "track_inventory", nullable = false)
    private boolean trackInventory;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected Ingredient() {
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public UUID baseUnitId() {
        return baseUnitId;
    }

    public boolean active() {
        return active;
    }

    public boolean trackInventory() {
        return trackInventory;
    }
}
