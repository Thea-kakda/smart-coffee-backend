package com.smartcoffee.modules.promotion.persistence;

import com.smartcoffee.modules.promotion.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRedemptionRepository extends JpaRepository<PromotionRedemption, UUID> {
    long countByPromotionIdAndCustomerIdAndStatusIn(UUID promotion, UUID customer,
            Collection<RedemptionStatus> statuses);

    Optional<PromotionRedemption> findByPromotionIdAndOrderId(UUID promotion, UUID order);

    List<PromotionRedemption> findByOrderId(UUID order);
}
