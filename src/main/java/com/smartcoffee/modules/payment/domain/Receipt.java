package com.smartcoffee.modules.payment.domain;

import com.smartcoffee.common.exception.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(schema = "payment", name = "receipts")
public class Receipt {

    @Id
    @Column(name = "receipt_id")
    private UUID id;

    @Column(name = "receipt_number", nullable = false, unique = true)
    private String number;

    @Column(name = "payment_id", nullable = false, unique = true)
    private UUID paymentId;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReceiptStatus status;

    @Column(
            name = "receipt_snapshot",
            nullable = false,
            columnDefinition = "jsonb"
    )
    private String snapshot;

    @Column(name = "object_key")
    private String objectKey;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected Receipt() {
    }

    public static Receipt pending(
            UUID payment,
            UUID order,
            UUID store,
            String snapshot) {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment ID must not be null");
        }

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order ID must not be null");
        }

        if (store == null) {
            throw new IllegalArgumentException(
                    "Store ID must not be null");
        }

        if (snapshot == null || snapshot.isBlank()) {
            throw new IllegalArgumentException(
                    "Receipt snapshot must not be blank");
        }

        var receipt = new Receipt();

        receipt.id = UUID.randomUUID();
        receipt.number = "RCP-" + receipt.id;
        receipt.paymentId = payment;
        receipt.orderId = order;
        receipt.storeId = store;
        receipt.status = ReceiptStatus.PENDING;
        receipt.snapshot = snapshot;
        receipt.createdAt = Instant.now();

        return receipt;
    }

    public UUID id() {
        return id;
    }

    public String number() {
        return number;
    }

    public UUID paymentId() {
        return paymentId;
    }

    public UUID orderId() {
        return orderId;
    }

    public UUID storeId() {
        return storeId;
    }

    public ReceiptStatus status() {
        return status;
    }

    public String snapshot() {
        return snapshot;
    }

    public String objectKey() {
        return objectKey;
    }

    public Instant issuedAt() {
        return issuedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public long version() {
        return version;
    }

    public void issued(String objectKey) {
        if (status == ReceiptStatus.ISSUED
                && Objects.equals(this.objectKey, objectKey)) {
            return;
        }

        if (status != ReceiptStatus.PENDING) {
            throw new ConflictException(
                    "RECEIPT_STATE_CONFLICT",
                    "Only a pending receipt can be issued");
        }

        if (objectKey == null || objectKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Receipt object key must not be blank");
        }

        this.objectKey = objectKey;
        this.status = ReceiptStatus.ISSUED;
        this.issuedAt = Instant.now();
    }

    public void failed() {
        if (status == ReceiptStatus.FAILED) {
            return;
        }

        if (status != ReceiptStatus.PENDING) {
            throw new ConflictException(
                    "RECEIPT_STATE_CONFLICT",
                    "Only a pending receipt can be marked as failed");
        }

        this.status = ReceiptStatus.FAILED;
    }
}
