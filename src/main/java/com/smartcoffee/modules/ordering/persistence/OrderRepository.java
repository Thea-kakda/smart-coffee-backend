package com.smartcoffee.modules.ordering.persistence;

import com.smartcoffee.modules.ordering.domain.Order;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    @EntityGraph(attributePaths = { "items", "items.customizations" })
    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);

    Page<Order> findByCustomerIdOrderByOrderedAtDesc(UUID customerId, Pageable p);

    boolean existsByCartId(UUID cartId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id=:id")
    Optional<Order> lock(@Param("id") UUID id);
}
