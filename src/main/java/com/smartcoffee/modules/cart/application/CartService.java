package com.smartcoffee.modules.cart.application;

import com.smartcoffee.common.exception.*;
import com.smartcoffee.modules.cart.api.*;
import com.smartcoffee.modules.cart.domain.*;
import com.smartcoffee.modules.cart.persistence.*;
import com.smartcoffee.modules.organization.persistence.StoreRepository;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartRepository carts;
    private final CartItemRepository items;
    private final CartCatalogGateway catalog;
    private final CartCustomizationValidator validator;
    private final CurrentCustomerResolver customers;
    private final StoreRepository stores;
    private final CartMapper mapper;

    public CartService(CartRepository carts, CartItemRepository items, CartCatalogGateway catalog,
            CartCustomizationValidator validator, CurrentCustomerResolver customers, StoreRepository stores,
            CartMapper mapper) {
        this.carts = carts;
        this.items = items;
        this.catalog = catalog;
        this.validator = validator;
        this.customers = customers;
        this.stores = stores;
        this.mapper = mapper;
    }

    @Transactional
    public CartResponse current(UUID userId, UUID storeId) {
        UUID customerId = customers.customerId(userId);
        var store = stores.findByIdAndActiveTrue(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
        Cart cart = carts
                .findFirstByCustomerIdAndStoreIdAndStatusOrderByCreatedAtDesc(customerId, storeId, CartStatus.ACTIVE)
                .orElseGet(() -> carts.save(Cart.customer(customerId, userId, storeId, store.defaultCurrency(),
                        Instant.now().plus(Duration.ofHours(24)))));
        cart.requireActive();
        return mapper.response(cart);
    }

    @Transactional
    public CartResponse add(UUID userId, AddCartItemRequest request) {
        UUID customerId = customers.customerId(userId);
        Cart cart = activeCart(customerId, request.storeId());
        var offer = catalog.product(request.storeId(), request.productId());
        if (!offer.available())
            throw new ConflictException("PRODUCT_UNAVAILABLE", "Product is unavailable");
        if (!cart.currencyCode().equals(offer.currency()))
            throw new ConflictException("CURRENCY_MISMATCH", "Product currency does not match cart");
        var selections = validator.validate(catalog.groupRules(request.productId()), request.customizations());
        cart.add(CartItem.create(offer.productId(), offer.productCode(), offer.productName(), request.quantity(),
                offer.unitPrice(), request.note(), selections));
        cart.extend(Instant.now().plus(Duration.ofHours(24)));
        return mapper.response(cart);
    }

    @Transactional
    public CartResponse updateQuantity(UUID userId, UUID cartId, UUID itemId, int quantity) {
        Cart cart = ownedLock(userId, cartId);
        CartItem item = cart.items().stream().filter(x -> x.id().equals(itemId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        item.quantity(quantity);
        cart.extend(Instant.now().plus(Duration.ofHours(24)));
        return mapper.response(cart);
    }

    @Transactional
    public CartResponse remove(UUID userId, UUID cartId, UUID itemId) {
        Cart cart = ownedLock(userId, cartId);
        cart.remove(itemId);
        return mapper.response(cart);
    }

    @Transactional
    public CartResponse clear(UUID userId, UUID cartId) {
        Cart cart = ownedLock(userId, cartId);
        cart.clear();
        return mapper.response(cart);
    }

    private Cart activeCart(UUID customerId, UUID storeId) {
        if (stores.findByIdAndActiveTrue(storeId).isEmpty())
            throw new ResourceNotFoundException("Store not found");
        return carts
                .findFirstByCustomerIdAndStoreIdAndStatusOrderByCreatedAtDesc(customerId, storeId, CartStatus.ACTIVE)
                .orElseGet(() -> carts.save(Cart.customer(customerId, customerId, storeId,
                        stores.findById(storeId).orElseThrow().defaultCurrency(),
                        Instant.now().plus(Duration.ofHours(24)))));
    }

    private Cart ownedLock(UUID userId, UUID cartId) {
        UUID customerId = customers.customerId(userId);
        Cart c = carts.lockOwned(cartId, customerId).orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        c.requireActive();
        return c;
    }
}
