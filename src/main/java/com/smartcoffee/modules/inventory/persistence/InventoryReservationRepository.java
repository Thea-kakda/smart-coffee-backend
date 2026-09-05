package com.smartcoffee.modules.inventory.persistence;

import com.smartcoffee.modules.inventory.domain.*;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "lines")
    @Query("select r from InventoryReservation r where r.id=:id")
    Optional<InventoryReservation> lock(@Param("id") UUID id);

    Optional<InventoryReservation> findByOrderId(UUID orderId);

    @Query("select r.id from InventoryReservation r where r.status='ACTIVE' and r.expiresAt<=:now order by r.expiresAt")
    List<UUID> expired(@Param("now") Instant now, Pageable page);
}
