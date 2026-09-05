package com.smartcoffee.infrastructure.realtime;

import com.smartcoffee.common.security.*;
import java.util.UUID;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.stereotype.Component;

@Component
public class WebSocketAuthorizationInterceptor implements ChannelInterceptor {
    private final CurrentActorProvider actors;

    public WebSocketAuthorizationInterceptor(CurrentActorProvider actors) {
        this.actors = actors;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor a = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (a == null)
            return message;
        if (StompCommand.SUBSCRIBE.equals(a.getCommand())) {
            var actor = actors.require();
            String d = a.getDestination();
            if (d != null && d.startsWith("/topic/stores/")) {
                String store = d.substring("/topic/stores/".length()).split("/")[0];
                if (!actor.canAccessStore(UUID.fromString(store)))
                    throw new org.springframework.security.access.AccessDeniedException("Store subscription denied");
            }
            if (d != null && d.startsWith("/user/") && a.getUser() != null
                    && !a.getUser().getName().equals(actor.userId().toString()))
                throw new org.springframework.security.access.AccessDeniedException("User subscription denied");
        }
        return message;
    }
}
