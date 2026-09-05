package com.smartcoffee.modules.promotion.domain;

import com.smartcoffee.common.exception.ConflictException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "promotion", name = "promotion_redemptions", uniqueConstraints = @UniqueConstraint(columnNames = {
        "promotion_id", "order_id" }))
public class PromotionRedemption {
    @Id
    @Column(name = "redemption_id")
    private UUID id;
    @Column(name = "promotion_id", nullable = false)
    private UUID promotionId;
    @Column(name = "customer_id")
    private UUID customerId;
    @Column(name = "order_id", nullable = false)
    private UUID orderId;
    @Column(name = "store_id", nullable = false)
    private UUID storeId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RedemptionStatus status;
    @Column(name = "discount_amount", nullable = false, precision = 14, scale = 4)
    private BigDecimal discountAmount;
    @Column(name = "currency_code", nullable = false)
    private String currency;
    @Column(name = "reserved_at", nullable = false)
    private Instant reservedAt;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @Column(name = "redeemed_at")
    private Instant redeemedAt;
    @Column(name = "released_at")
    private Instant releasedAt;
    @Version
    private long version;

    protected PromotionRedemption() {
    }

    public static PromotionRedemption reserve(UUID promotion, UUID customer, UUID order, UUID store,
            BigDecimal discount, String currency, Instant expires) {
        var r = new PromotionRedemption();
        r.id = UUID.randomUUID();
        r.promotionId = promotion;
        r.customerId = customer;
        r.orderId = order;
        r.storeId = store;
        r.discountAmount = discount;
        r.currency = currency;
        r.status = RedemptionStatus.RESERVED;
        r.reservedAt = Instant.now();
        r.expiresAt = expires;
        return r;
    }

    private void active() {
        if (status != RedemptionStatus.RESERVED)
            throw new ConflictException("PROMOTION_REDEMPTION_CONFLICT", "Redemption is not reserved");
    }

    public void redeem() {
        active();
        status = RedemptionStatus.REDEEMED;
        redeemedAt = Instant.now();
    }

    public void release() {
        active();
        status = RedemptionStatus.RELEASED;
        releasedAt = Instant.now();
    }

    public UUID id() {
        return id;
    }

    public UUID promotionId() {
        return promotionId;
    }

    public UUID orderId() {
        return orderId;
    }

    public RedemptionStatus status() {
        return status;
    }

    public BigDecimal discountAmount() {
        return discountAmount;
    }
}
