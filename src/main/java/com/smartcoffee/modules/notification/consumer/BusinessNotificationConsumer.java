package com.smartcoffee.modules.notification.consumer;

import com.fasterxml.jackson.databind.*;
import com.smartcoffee.infrastructure.messaging.inbox.ConsumerInboxService;
import com.smartcoffee.modules.notification.application.NotificationCreationService;
import com.smartcoffee.modules.notification.domain.DeliveryChannel;
import java.util.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BusinessNotificationConsumer {
    private final ConsumerInboxService inbox;
    private final NotificationCreationService notifications;
    private final ObjectMapper json;

    public BusinessNotificationConsumer(ConsumerInboxService i, NotificationCreationService n, ObjectMapper j) {
        inbox = i;
        notifications = n;
        json = j;
    }

    @RabbitListener(queues = "${app.notification.queue:smartcoffee.notification}")
    public void receive(String raw) {
        try {
            JsonNode e = json.readTree(raw);
            UUID event = UUID.fromString(e.path("eventId").asText());
            String type = e.path("eventType").asText();
            int version = e.path("eventVersion").asInt(1);
            inbox.processOnce("notification", event, type, version, () -> {
                JsonNode p = e.path("payload");
                if (!p.hasNonNull("userId"))
                    return;
                UUID user = UUID.fromString(p.path("userId").asText());
                notifications.create(event, type, "ORDER", "notification." + type.toLowerCase(), p.toString(),
                        p.path("actionUrl").asText(null), p.path("entityType").asText(null),
                        p.hasNonNull("entityId") ? UUID.fromString(p.path("entityId").asText()) : null,
                        List.of(new NotificationCreationService.Recipient(user, "km-KH",
                                Set.of(DeliveryChannel.WEBSOCKET, DeliveryChannel.PUSH))));
            });
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid notification event", ex);
        }
    }
}
