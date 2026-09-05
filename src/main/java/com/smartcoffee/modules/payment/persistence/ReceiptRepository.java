package com.smartcoffee.modules.payment.persistence;

import com.smartcoffee.modules.payment.domain.Receipt;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {
    Optional<Receipt> findByPaymentId(UUID paymentId);
}
