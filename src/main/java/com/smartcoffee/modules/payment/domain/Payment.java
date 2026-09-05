package com.smartcoffee.modules.payment.domain;

import com.smartcoffee.common.exception.ConflictException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "payment", name = "payments")
public class Payment {
    @Id
    @Column(name = "payment_id")
    private UUID id;
    @Column(name = "payment_reference", nullable = false, unique = true)
    private String reference;
    @Column(name = "order_id", nullable = false)
    private UUID orderId;
    @Column(name = "store_id", nullable = false)
    private UUID storeId;
    @Column(name = "payment_method_id", nullable = false)
    private UUID methodId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
    @Column(name = "currency_code", nullable = false)
    private String currency;
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal amount;
    @Column(name = "amount_received", precision = 14, scale = 4)
    private BigDecimal amountReceived;
    @Column(name = "change_amount", precision = 14, scale = 4)
    private BigDecimal changeAmount;
    @Column(name = "provider_name")
    private String providerName;
    @Column(name = "provider_reference")
    private String providerReference;
    @Column(name = "failure_code")
    private String failureCode;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @Column(name = "paid_at")
    private Instant paidAt;
    @Column(name = "failed_at")
    private Instant failedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected Payment() {
    }

    public static Payment pending(UUID order, UUID store, UUID method, String currency, BigDecimal amount,
            Instant expiry) {
        var p = new Payment();
        p.id = UUID.randomUUID();
        p.reference = "PAY-" + p.id;
        p.orderId = order;
        p.storeId = store;
        p.methodId = method;
        p.currency = currency;
        p.amount = amount;
        p.status = PaymentStatus.PENDING;
        p.expiresAt = expiry;
        p.createdAt = Instant.now();
        p.updatedAt = p.createdAt;
        return p;
    }

    private void requireOpen() {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING)
            throw new ConflictException("PAYMENT_STATE_CONFLICT", "Payment is not open");
    }

    public void processing(String provider, String providerRef) {
        requireOpen();
        status = PaymentStatus.PROCESSING;
        providerName = provider;
        providerReference = providerRef;
        updatedAt = Instant.now();
    }

    public void paid(BigDecimal received, BigDecimal change) {
        requireOpen();
        status = PaymentStatus.PAID;
        amountReceived = received;
        changeAmount = change;
        paidAt = updatedAt = Instant.now();
    }

    public void failed(String code) {
        requireOpen();
        status = PaymentStatus.FAILED;
        failureCode = code;
        failedAt = updatedAt = Instant.now();
    }

    public void expired() {
        requireOpen();
        status = PaymentStatus.EXPIRED;
        updatedAt = Instant.now();
    }

    public UUID id() {
        return id;
    }

    public UUID orderId() {
        return orderId;
    }

    public UUID storeId() {
        return storeId;
    }

    public UUID methodId() {
        return methodId;
    }

    public String reference() {
        return reference;
    }

    public PaymentStatus status() {
        return status;
    }

    public String currency() {
        return currency;
    }

    public BigDecimal amount() {
        return amount;
    }

    public BigDecimal amountReceived() {
        return amountReceived;
    }

    public BigDecimal changeAmount() {
        return changeAmount;
    }

    public String providerReference() {
        return providerReference;
    }

    public String failureCode() {
        return failureCode;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant paidAt() {
        return paidAt;
    }
    //add

}
