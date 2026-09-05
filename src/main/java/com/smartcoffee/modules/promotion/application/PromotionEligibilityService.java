package com.smartcoffee.modules.promotion.application;

import com.smartcoffee.modules.promotion.api.*;
import com.smartcoffee.modules.promotion.domain.*;
import com.smartcoffee.modules.promotion.persistence.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionEligibilityService {
    private final PromotionRepository promotions;
    private final PromotionRedemptionRepository redemptions;
    private final JdbcTemplate jdbc;

    public PromotionEligibilityService(PromotionRepository p, PromotionRedemptionRepository r, JdbcTemplate j) {
        promotions = p;
        redemptions = r;
        jdbc = j;
    }

    @Transactional(readOnly = true)
    public PromotionResponse validate(PromotionValidationRequest q) {
        Promotion p = q.promotionCode() == null
                ? promotions.automatic(Instant.now()).stream().filter(x -> eligible(x, q)).findFirst().orElse(null)
                : promotions.findByCodeAndStatus(q.promotionCode().trim().toUpperCase(), PromotionStatus.ACTIVE)
                        .orElse(null);
        if (p == null)
            return new PromotionResponse(null, q.promotionCode(), null, false, java.math.BigDecimal.ZERO,
                    q.currencyCode(), "PROMOTION_NOT_FOUND");
        if (!eligible(p, q))
            return new PromotionResponse(p.id(), p.code(), p.name(), false, java.math.BigDecimal.ZERO, q.currencyCode(),
                    "PROMOTION_NOT_ELIGIBLE");
        return new PromotionResponse(p.id(), p.code(), p.name(), true, p.discount(q.subtotal()), q.currencyCode(),
                null);
    }

    private boolean eligible(Promotion p, PromotionValidationRequest q) {
        if (!p.eligibleAt(Instant.now()) || q.subtotal().compareTo(p.minimumOrderAmount()) < 0)
            return false;
        if (p.currency() != null && !p.currency().equals(q.currencyCode()))
            return false;
        boolean store = jdbc.queryForObject(
                "select not exists(select 1 from promotion.promotion_stores where promotion_id=?) or exists(select 1 from promotion.promotion_stores where promotion_id=? and store_id=?)",
                Boolean.class, p.id(), p.id(), q.storeId());
        if (!store)
            return false;
        boolean product = jdbc.queryForObject(
                "select not exists(select 1 from promotion.promotion_products where promotion_id=?) or exists(select 1 from promotion.promotion_products where promotion_id=? and product_id=any(?))",
                Boolean.class, p.id(), p.id(),
                q.productIds() == null ? new UUID[0] : q.productIds().toArray(UUID[]::new));
        if (!product)
            return false;
        return p.perCustomerLimit() == null || redemptions.countByPromotionIdAndCustomerIdAndStatusIn(p.id(),
                q.customerId(), List.of(RedemptionStatus.RESERVED, RedemptionStatus.REDEEMED)) < p.perCustomerLimit();
    }
}
