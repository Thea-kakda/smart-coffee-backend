package com.smartcoffee.modules.rbac.persistence;

import com.smartcoffee.modules.rbac.domain.Role;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByCode(String code);
}
