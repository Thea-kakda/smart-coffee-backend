package com.smartcoffee.modules.catalog.persistence;
import com.smartcoffee.modules.catalog.domain.CustomizationOption;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomizationOptionRepository extends JpaRepository<CustomizationOption,UUID> { List<CustomizationOption> findByGroupIdAndActiveTrueOrderByDisplayOrderAscNameAsc(UUID groupId); }
