package com.smartcoffee.modules.catalog.persistence;
import com.smartcoffee.modules.catalog.domain.ProductCategory;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductCategoryRepository extends JpaRepository<ProductCategory,UUID> { List<ProductCategory> findByActiveTrueOrderByDisplayOrderAscNameAsc(); Optional<ProductCategory> findByIdAndActiveTrue(UUID id); }
