package com.smartcoffee.modules.audit.application;

import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.modules.audit.domain.AuditLog;
import com.smartcoffee.modules.audit.persistence.AuditLogRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditWriter {
    private final AuditLogRepository logs;
    private final AuditRedactionService redaction;

    public AuditWriter(AuditLogRepository l, AuditRedactionService r) {
        logs = l;
        redaction = r;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void success(UUID actor, UUID store, String action, String category, String aggregateType, UUID aggregate,
            Object before, Object after, String reason) {
        var c = CorrelationContext.get();
        logs.save(AuditLog.create("USER", actor, store, action, category, aggregateType, aggregate, "SUCCESS", reason,
                redaction.safe(before), redaction.safe(after), c == null ? null : c.requestId(),
                c == null ? null : c.correlationId(), "REST"));
    }
}
