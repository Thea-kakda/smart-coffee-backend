package com.smartcoffee.modules.promotion.domain;

import jakarta.persistence.*;
import java.math.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "promotion", name = "promotions")
public class Promotion {
    @Id
    @Column(name = "promotion_id")
    private UUID id;
    @Column(name = "promotion_code", unique = true)
    private String code;
    @Column(name = "promotion_name", nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false)
    private DiscountType discountType;
    @Column(name = "discount_value", nullable = false, precision = 14, scale = 4)
    private BigDecimal value;
    @Column(name = "minimum_order_amount", nullable = false, precision = 14, scale = 4)
    private BigDecimal minimumOrderAmount;
    @Column(name = "maximum_discount_amount", precision = 14, scale = 4)
    private BigDecimal maximumDiscountAmount;
    @Column(name = "currency_code")
    private String currency;
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;
    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PromotionStatus status;
    @Column(name = "usage_limit")
    private Integer usageLimit;
    @Column(name = "per_customer_limit")
    private Integer perCustomerLimit;
    @Column(name = "usage_count", nullable = false)
    private int usageCount;
    @Column(nullable = false)
    private boolean stackable;
    @Column(nullable = false)
    private boolean automatic;
    @Column(nullable = false)
    private int priority;
    @Version
    private long version;

    protected Promotion() {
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

    public boolean eligibleAt(Instant now) {
        return status == PromotionStatus.ACTIVE && !now.isBefore(startsAt) && now.isBefore(endsAt);
    }

    public BigDecimal discount(BigDecimal subtotal) {
        BigDecimal d = discountType == DiscountType.PERCENTAGE ? subtotal.multiply(value.movePointLeft(2)) : value;
        if (maximumDiscountAmount != null && d.compareTo(maximumDiscountAmount) > 0)
            d = maximumDiscountAmount;
        return d.min(subtotal).setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal minimumOrderAmount() {
        return minimumOrderAmount;
    }

    public String currency() {
        return currency;
    }

    public Integer usageLimit() {
        return usageLimit;
    }

    public Integer perCustomerLimit() {
        return perCustomerLimit;
    }

    public int usageCount() {
        return usageCount;
    }

    public boolean automatic() {
        return automatic;
    }

    public int priority() {
        return priority;
    }
}
