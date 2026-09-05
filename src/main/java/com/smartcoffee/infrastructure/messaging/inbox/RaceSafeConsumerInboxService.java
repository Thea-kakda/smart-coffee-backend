package com.smartcoffee.infrastructure.messaging.inbox;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RaceSafeConsumerInboxService {

    private final JdbcTemplate jdbc;

    public RaceSafeConsumerInboxService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public boolean processOnce(
            String consumer,
            UUID eventId,
            String eventType,
            int version,
            Runnable action) {

        int inserted = jdbc.update("""
                INSERT INTO integration.consumer_inbox (
                    inbox_id,
                    consumer_name,
                    event_id,
                    event_type,
                    event_version,
                    status,
                    received_at,
                    version
                )
                VALUES (
                    ?,
                    ?,
                    ?,
                    ?,
                    ?,
                    'PROCESSING',
                    CURRENT_TIMESTAMP,
                    0
                )
                ON CONFLICT (consumer_name, event_id)
                DO NOTHING
                """,
                UUID.randomUUID(),
                consumer,
                eventId,
                eventType,
                version
        );

        // Another consumer/thread already processed this event.
        if (inserted == 0) {
            return false;
        }

        // Execute the actual event handling.
        action.run();

        // Mark the inbox record as successfully processed.
        jdbc.update("""
                UPDATE integration.consumer_inbox
                SET status = 'PROCESSED',
                    processed_at = CURRENT_TIMESTAMP
                WHERE consumer_name = ?
                  AND event_id = ?
                """,
                consumer,
                eventId
        );

        return true;
    }
}