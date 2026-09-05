package com.smartcoffee.modules.cart.domain;

import com.smartcoffee.common.exception.ValidationException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(schema = "cart", name = "cart_items")
public class CartItem {
    @Id
    @Column(name = "cart_item_id")
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    @Column(name = "product_code_snapshot", nullable = false, length = 50)
    private String productCode;
    @Column(name = "product_name_snapshot", nullable = false, length = 150)
    private String productName;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "unit_base_price_snapshot", nullable = false, precision = 14, scale = 4)
    private BigDecimal unitBasePrice;
    @Column(length = 500)
    private String note;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    @Column(nullable = false)
    private long version;
    @OneToMany(mappedBy = "cartItem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("groupName ASC, optionName ASC")
    private List<CartItemCustomization> customizations = new ArrayList<>();

    protected CartItem() {
    }

    public static CartItem create(UUID productId, String code, String name, int quantity, BigDecimal price, String note,
            List<CartItemCustomization> values) {
        if (quantity <= 0)
            throw new ValidationException("Quantity must be positive");
        CartItem i = new CartItem();
        i.id = UUID.randomUUID();
        i.productId = productId;
        i.productCode = code;
        i.productName = name;
        i.quantity = quantity;
        i.unitBasePrice = price;
        i.note = note;
        i.createdAt = Instant.now();
        i.updatedAt = i.createdAt;
        values.forEach(i::addCustomization);
        return i;
    }

    void attach(Cart cart) {
        this.cart = cart;
    }

    private void addCustomization(CartItemCustomization c) {
        c.attach(this);
        customizations.add(c);
    }

    public void quantity(int value) {
        if (value <= 0)
            throw new ValidationException("Quantity must be positive");
        quantity = value;
        updatedAt = Instant.now();
    }

    public UUID id() {
        return id;
    }

    public UUID productId() {
        return productId;
    }

    public String productCode() {
        return productCode;
    }

    public String productName() {
        return productName;
    }

    public int quantity() {
        return quantity;
    }

    public BigDecimal unitBasePrice() {
        return unitBasePrice;
    }

    public String note() {
        return note;
    }

    public List<CartItemCustomization> customizations() {
        return Collections.unmodifiableList(customizations);
    }

    public BigDecimal unitCustomizationPrice() {
        return customizations.stream()
                .map(c -> c.additionalPrice())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
    }

    public BigDecimal lineTotal() {
        return unitBasePrice.add(unitCustomizationPrice()).multiply(BigDecimal.valueOf(quantity));
    }
}
