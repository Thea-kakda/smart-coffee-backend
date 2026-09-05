package com.smartcoffee.infrastructure.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

public record EventEnvelope(UUID eventId, String eventType, int eventVersion, String aggregateType, UUID aggregateId,
        UUID storeId, Instant occurredAt, UUID correlationId, UUID causationId, JsonNode payload) {
}
