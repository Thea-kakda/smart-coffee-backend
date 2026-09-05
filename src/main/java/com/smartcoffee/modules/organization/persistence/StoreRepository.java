package com.smartcoffee.modules.organization.persistence;

import com.smartcoffee.modules.organization.domain.Store;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, UUID> {
    Optional<Store> findByIdAndActiveTrue(UUID id);
    Page<Store> findByActiveTrueAndNameContainingIgnoreCase(String search, Pageable pageable);
}
