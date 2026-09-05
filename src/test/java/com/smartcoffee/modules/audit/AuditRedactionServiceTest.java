package com.smartcoffee.modules.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcoffee.modules.audit.application.AuditRedactionService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuditRedactionServiceTest {
    @Test
    void redactsSecretsRecursively() {
        String json = new AuditRedactionService(new ObjectMapper())
                .safe(Map.of("email", "a@example.com", "password", "secret", "nested", Map.of("refreshToken", "abc")));
        assertFalse(json.contains("secret"));
        assertFalse(json.contains("abc"));
        assertTrue(json.contains("[REDACTED]"));
    }
}
