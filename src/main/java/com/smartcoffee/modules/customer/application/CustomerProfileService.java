package com.smartcoffee.modules.customer.application;

import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.customer.api.*;
import com.smartcoffee.modules.customer.domain.CustomerProfile;
import com.smartcoffee.modules.customer.persistence.CustomerProfileRepository;
import com.smartcoffee.modules.organization.persistence.StoreRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerProfileService {
    private final CustomerProfileRepository profiles;
    private final StoreRepository stores;
    public CustomerProfileService(CustomerProfileRepository profiles, StoreRepository stores) {
        this.profiles = profiles; this.stores = stores;
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse getByUser(UUID userId) {
        return profiles.findByUserId(userId).map(this::response)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
    }

    @Transactional
    public CustomerProfileResponse update(UUID userId, UpdateCustomerProfileRequest request) {
        CustomerProfile profile = profiles.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        if (request.preferredStoreId() != null && stores.findByIdAndActiveTrue(request.preferredStoreId()).isEmpty())
            throw new ResourceNotFoundException("Preferred store not found");
        profile.update(request.preferredStoreId(), request.birthDate(), request.marketingOptIn());
        return response(profile);
    }

    private CustomerProfileResponse response(CustomerProfile p) {
        return new CustomerProfileResponse(p.id(), p.userId(), p.preferredStoreId(), p.loyaltyNumber(), p.birthDate(), p.marketingOptIn());
    }
}
