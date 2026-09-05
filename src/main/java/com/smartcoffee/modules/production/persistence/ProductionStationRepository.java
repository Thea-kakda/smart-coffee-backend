package com.smartcoffee.modules.production.persistence;

import com.smartcoffee.modules.production.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductionStationRepository extends JpaRepository<ProductionStation, UUID> {
    Optional<ProductionStation> findByStoreIdAndCodeAndActiveTrue(UUID store, String code);

    Optional<ProductionStation> findByStoreIdAndTypeAndActiveTrue(UUID store, StationType type);
}
