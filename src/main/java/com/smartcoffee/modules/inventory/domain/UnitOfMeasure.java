package com.smartcoffee.modules.inventory.domain;

import jakarta.persistence.*;
import java.math.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "inventory", name = "units_of_measure")
public class UnitOfMeasure {
    @Id
    @Column(name = "unit_id")
    private UUID id;
    @Column(name = "unit_code", nullable = false, unique = true, length = 20)
    private String code;
    @Column(name = "unit_name", nullable = false, length = 60)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "unit_type", nullable = false, length = 20)
    private UnitType type;
    @Column(name = "decimal_scale", nullable = false)
    private int decimalScale;
    @Column(name = "conversion_factor_to_base", nullable = false, precision = 20, scale = 8)
    private BigDecimal conversionFactorToBase;
    @Column(name = "base_unit", nullable = false)
    private boolean baseUnit;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected UnitOfMeasure() {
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

    public UnitType type() {
        return type;
    }

    public int decimalScale() {
        return decimalScale;
    }

    public BigDecimal factor() {
        return conversionFactorToBase;
    }

    public boolean baseUnit() {
        return baseUnit;
    }

    public boolean active() {
        return active;
    }

    public BigDecimal toBase(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        return quantity.multiply(conversionFactorToBase).setScale(decimalScale, RoundingMode.HALF_UP);
    }

    public BigDecimal fromBase(BigDecimal quantity) {
        return quantity.divide(conversionFactorToBase, decimalScale, RoundingMode.HALF_UP);
    }
}
