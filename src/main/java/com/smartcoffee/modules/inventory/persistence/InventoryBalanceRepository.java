package com.smartcoffee.modules.inventory.persistence;

import com.smartcoffee.modules.inventory.domain.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, InventoryBalanceId> {
    @Modifying
    @Query(value = "update inventory.inventory_balances set reserved_stock=reserved_stock+:q,updated_at=current_timestamp,version=version+1 where store_id=:s and ingredient_id=:i and current_stock-reserved_stock>=:q", nativeQuery = true)
    int reserve(@Param("s") UUID store, @Param("i") UUID ingredient, @Param("q") BigDecimal quantity);

    @Modifying
    @Query(value = "update inventory.inventory_balances set reserved_stock=reserved_stock-:q,updated_at=current_timestamp,version=version+1 where store_id=:s and ingredient_id=:i and reserved_stock>=:q", nativeQuery = true)
    int release(@Param("s") UUID store, @Param("i") UUID ingredient, @Param("q") BigDecimal quantity);

    @Modifying
    @Query(value = "update inventory.inventory_balances set current_stock=current_stock-:q,reserved_stock=reserved_stock-:q,updated_at=current_timestamp,version=version+1 where store_id=:s and ingredient_id=:i and current_stock>=:q and reserved_stock>=:q", nativeQuery = true)
    int consume(@Param("s") UUID store, @Param("i") UUID ingredient, @Param("q") BigDecimal quantity);

    @Query(value = "select * from inventory.inventory_balances where store_id=:s order by ingredient_id", nativeQuery = true)
    List<InventoryBalance> byStore(@Param("s") UUID store);
}
