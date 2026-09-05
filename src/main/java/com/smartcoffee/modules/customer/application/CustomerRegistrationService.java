package com.smartcoffee.modules.customer.application;

import com.smartcoffee.common.exception.InfrastructureException;
import com.smartcoffee.modules.customer.domain.CustomerProfile;
import com.smartcoffee.modules.customer.persistence.CustomerProfileRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerRegistrationService {
    private final CustomerProfileRepository profiles;
    private final JdbcTemplate jdbc;
    public CustomerRegistrationService(CustomerProfileRepository profiles, JdbcTemplate jdbc) { this.profiles = profiles; this.jdbc = jdbc; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void initialize(UUID userId) {
        profiles.save(CustomerProfile.create(userId));
        int inserted = jdbc.update("""
            insert into identity.user_role_assignments(assignment_id,user_id,role_id,store_id,assigned_at)
            select ?, ?, role_id, null, ? from identity.roles where role_code='CUSTOMER'
            on conflict do nothing
            """, UUID.randomUUID(), userId, Instant.now());
        if (inserted != 1) throw new InfrastructureException("CUSTOMER_ROLE_NOT_CONFIGURED", "CUSTOMER role is not configured");
    }
}
