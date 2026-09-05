package com.smartcoffee.modules.catalog.persistence;
import com.smartcoffee.modules.catalog.domain.Product;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product,UUID> { Optional<Product> findByIdAndActiveTrue(UUID id); }
