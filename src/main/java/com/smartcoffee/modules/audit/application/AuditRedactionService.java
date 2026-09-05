package com.smartcoffee.modules.audit.application;

import com.fasterxml.jackson.databind.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class AuditRedactionService {
    private static final Set<String> SENSITIVE = Set.of("password", "passwordHash", "accessToken", "refreshToken",
            "secret", "authorization", "deviceToken", "privateKey");
    private final ObjectMapper json;

    public AuditRedactionService(ObjectMapper j) {
        json = j;
    }

    public String safe(Object value) {
        if (value == null)
            return null;
        JsonNode node = json.valueToTree(value);
        redact(node);
        return node.toString();
    }

    private void redact(JsonNode n) {
        if (n.isObject()) {
            var o = (com.fasterxml.jackson.databind.node.ObjectNode) n;
            var names = new ArrayList<String>();
            o.fieldNames().forEachRemaining(names::add);
            for (String k : names) {
                if (SENSITIVE.stream().anyMatch(s -> s.equalsIgnoreCase(k)))
                    o.put(k, "[REDACTED]");
                else
                    redact(o.get(k));
            }
        } else if (n.isArray())
            n.forEach(this::redact);
    }
}
