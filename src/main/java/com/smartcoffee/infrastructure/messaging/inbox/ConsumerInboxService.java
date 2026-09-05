package com.smartcoffee.infrastructure.messaging.inbox;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsumerInboxService {
    private final ConsumerInboxRepository repo;

    public ConsumerInboxService(ConsumerInboxRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public boolean processOnce(String consumer, UUID eventId, String type, int version, Runnable action) {
        if (repo.existsByConsumerNameAndEventId(consumer, eventId))
            return false;
        var row = repo.saveAndFlush(new ConsumerInbox(consumer, eventId, type, version));
        action.run();
        row.processed();
        return true;
    }
}
