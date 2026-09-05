package com.smartcoffee.infrastructure.messaging.outbox;

import com.smartcoffee.infrastructure.messaging.EventEnvelope;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "integration", name = "outbox_events")
public class OutboxEvent {
    @Id
    @Column(name = "outbox_event_id")
    private UUID id = UUID.randomUUID();
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;
    @Column(name = "event_type", nullable = false)
    private String eventType;
    @Column(name = "event_version", nullable = false)
    private int eventVersion;
    @Column(name = "aggregate_type", nullable = false)
    private String aggregateType;
    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;
    @Column(name = "routing_key", nullable = false)
    private String routingKey;
    @Column(columnDefinition = "jsonb", nullable = false)
    private String payload;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(name = "available_at", nullable = false)
    private Instant availableAt;
    @Column(name = "published_at")
    private Instant publishedAt;
    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;
    @Version
    private long version;

    protected OutboxEvent() {
    }

    public OutboxEvent(EventEnvelope e, String routingKey, String payload) {
        this.eventId = e.eventId();
        this.eventType = e.eventType();
        this.eventVersion = e.eventVersion();
        this.aggregateType = e.aggregateType();
        this.aggregateId = e.aggregateId();
        this.routingKey = routingKey;
        this.payload = payload;
        this.status = OutboxStatus.PENDING;
        this.occurredAt = e.occurredAt();
        this.availableAt = Instant.now();
    }

    public UUID id() {
        return id;
    }

    public String routingKey() {
        return routingKey;
    }

    public String payload() {
        return payload;
    }

    // addddddddddd
    public static OutboxEvent rehydrate(
            UUID id,
            UUID eventId,
            String eventType,
            int eventVersion,
            String aggregateType,
            UUID aggregateId,
            String routingKey,
            String payload,
            OutboxStatus status,
            Instant occurredAt,
            Instant availableAt,
            Instant publishedAt,
            int attemptCount,
            long version) {

        var e = new OutboxEvent();

        e.id = id;
        e.eventId = eventId;
        e.eventType = eventType;
        e.eventVersion = eventVersion;
        e.aggregateType = aggregateType;
        e.aggregateId = aggregateId;
        e.routingKey = routingKey;
        e.payload = payload;
        e.status = status;
        e.occurredAt = occurredAt;
        e.availableAt = availableAt;
        e.publishedAt = publishedAt;
        e.attemptCount = attemptCount;
        e.version = version;

        return e;
    }

    // addddddddddd
    public void published() {
        status = OutboxStatus.PUBLISHED;
        publishedAt = Instant.now();
    }

    public void retry() {
        status = OutboxStatus.PENDING;
        attemptCount++;
        availableAt = Instant.now().plusSeconds(Math.min(300, 1L << Math.min(attemptCount, 8)));
    }
}
