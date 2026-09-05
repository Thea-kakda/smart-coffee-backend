package com.smartcoffee.modules.production.application;

import com.smartcoffee.common.exception.*;
import com.smartcoffee.infrastructure.messaging.*;
import com.smartcoffee.infrastructure.messaging.outbox.OutboxEventWriter;
import com.smartcoffee.modules.production.domain.*;
import com.smartcoffee.modules.production.persistence.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductionTicketService {
    private final ProductionOrderPort orders;
    private final ProductionStationRepository stations;
    private final ProductionTicketRepository tickets;
    private final OutboxEventWriter outbox;

    public ProductionTicketService(ProductionOrderPort o, ProductionStationRepository s, ProductionTicketRepository t,
            OutboxEventWriter out) {
        orders = o;
        stations = s;
        tickets = t;
        outbox = out;
    }

    @Transactional
    public List<UUID> createForOrder(UUID orderId) {
        var order = orders.load(orderId);
        if (!"CONFIRMED".equals(order.status()))
            throw new ConflictException("ORDER_STATE_CONFLICT", "Order must be confirmed");
        Map<UUID, List<ProductionTicketItem>> grouped = new LinkedHashMap<>();
        Map<UUID, ProductionStation> resolved = new HashMap<>();
        for (var i : order.items()) {
            String code = i.stationCode() == null || "UNASSIGNED".equals(i.stationCode()) ? "BARISTA" : i.stationCode();
            var station = stations.findByStoreIdAndCodeAndActiveTrue(order.storeId(), code)
                    .orElseThrow(() -> new InfrastructureException("PRODUCTION_STATION_MISSING",
                            "Production station not configured: " + code));
            resolved.put(station.id(), station);
            grouped.computeIfAbsent(station.id(), x -> new ArrayList<>()).add(new ProductionTicketItem(i.orderItemId(),
                    i.productName(), i.quantity(), String.join(", ", i.customizations())));
        }
        List<UUID> ids = new ArrayList<>();
        grouped.forEach((stationId, items) -> {
            String no = resolved.get(stationId).code() + "-" + order.orderNumber();
            var ticket = tickets.save(ProductionTicket.create(order.orderId(), order.storeId(), stationId, no, items));
            ids.add(ticket.id());
            var payload = new com.fasterxml.jackson.databind.ObjectMapper().createObjectNode()
                    .put("ticketId", ticket.id().toString()).put("orderId", order.orderId().toString())
                    .put("storeId", order.storeId().toString()).put("station", resolved.get(stationId).type().name());
            outbox.append(new EventEnvelope(UUID.randomUUID(), "ProductionTicketCreated", 1, "PRODUCTION_TICKET",
                    ticket.id(), order.storeId(), Instant.now(), null, null, payload), "production.ticket.created.v1");
        });
        return ids;
    }
}
