package com.smartcoffee.modules.inventory.persistence;

import com.smartcoffee.modules.inventory.domain.StockTransaction;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, UUID> {
}
