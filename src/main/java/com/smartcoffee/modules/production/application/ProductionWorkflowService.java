package com.smartcoffee.modules.production.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcoffee.common.exception.*;
import com.smartcoffee.infrastructure.idempotency.*;
import com.smartcoffee.infrastructure.messaging.*;
import com.smartcoffee.infrastructure.messaging.outbox.OutboxEventWriter;
import com.smartcoffee.infrastructure.realtime.RealtimeEventPublisher;
import com.smartcoffee.modules.production.api.ProductionTicketResponse;
import com.smartcoffee.modules.production.domain.*;
import com.smartcoffee.modules.production.persistence.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductionWorkflowService {
    private final ProductionTicketItemRepository items;
    private final ProductionTicketRepository tickets;
    private final ProductionStationRepository stations;
    private final ProductionOrderPort orders;
    private final ProductionInventoryPort inventory;
    private final ProductionMapper mapper;
    private final IdempotencyService idem;
    private final CanonicalRequestHasher hasher;
    private final OutboxEventWriter outbox;
    private final RealtimeEventPublisher realtime;
    private final ObjectMapper json;

    public record Action(UUID ticketItemId, String action) {
    }

    public ProductionWorkflowService(ProductionTicketItemRepository i, ProductionTicketRepository t,
            ProductionStationRepository s, ProductionOrderPort o, ProductionInventoryPort inv, ProductionMapper m,
            IdempotencyService id, CanonicalRequestHasher h, OutboxEventWriter out, RealtimeEventPublisher rt,
            ObjectMapper j) {
        items = i;
        tickets = t;
        stations = s;
        orders = o;
        inventory = inv;
        mapper = m;
        idem = id;
        hasher = h;
        outbox = out;
        realtime = rt;
        json = j;
    }

    @Transactional
    public ProductionTicketResponse start(UUID actor, UUID key, UUID itemId) {
        var claim = idem.claim("PRODUCTION_START", "USER", actor, key, hasher.hash(new Action(itemId, "START")),
                Duration.ofDays(1));
        if (claim.status() == IdempotencyStatus.COMPLETED)
            return replay(claim);
        var item = items.lock(itemId).orElseThrow(() -> new ResourceNotFoundException("Production item not found"));
        item.start(actor);
        var ticket = tickets.lock(findTicketId(itemId)).orElseThrow();
        boolean first = ticket.status() == ProductionStatus.PENDING;
        ticket.recalculate();
        if (first) {
            inventory.consumeForOrder(ticket.orderId(), actor);
            orders.markPreparing(ticket.orderId(), actor);
        }
        var station = stations.findById(ticket.stationId()).orElseThrow();
        event(ticket, item, "ProductionItemStarted", "production.item.started.v1");
        realtime.toStore(ticket.storeId().toString(), "production/" + station.type().name().toLowerCase(),
                payload(ticket, item, "PRODUCTION_ITEM_STARTED"));
        return complete(claim, mapper.response(ticket, station));
    }

    @Transactional
    public ProductionTicketResponse ready(UUID actor, UUID key, UUID itemId) {
        var claim = idem.claim("PRODUCTION_READY", "USER", actor, key, hasher.hash(new Action(itemId, "READY")),
                Duration.ofDays(1));
        if (claim.status() == IdempotencyStatus.COMPLETED)
            return replay(claim);
        var item = items.lock(itemId).orElseThrow(() -> new ResourceNotFoundException("Production item not found"));
        item.ready(actor);
        var ticket = tickets.lock(findTicketId(itemId)).orElseThrow();
        ticket.recalculate();
        var station = stations.findById(ticket.stationId()).orElseThrow();
        event(ticket, item, "ProductionItemReady", "production.item.ready.v1");
        if (tickets.findByOrderId(ticket.orderId()).stream().allMatch(t -> t.status() == ProductionStatus.READY)) {
            orders.markReady(ticket.orderId(), actor);
            realtime.toStore(ticket.storeId().toString(), "production/ready", payload(ticket, item, "ORDER_READY"));
        }
        return complete(claim, mapper.response(ticket, station));
    }

    private UUID findTicketId(UUID itemId) {
        return items.ticketId(itemId).orElseThrow(() -> new ResourceNotFoundException("Production ticket not found"));
    }

    private com.fasterxml.jackson.databind.node.ObjectNode payload(ProductionTicket t, ProductionTicketItem i,
            String type) {
        return json.createObjectNode().put("type", type).put("ticketId", t.id().toString())
                .put("ticketItemId", i.id().toString()).put("orderId", t.orderId().toString())
                .put("storeId", t.storeId().toString()).put("status", i.status().name());
    }

    private void event(ProductionTicket t, ProductionTicketItem i, String type, String route) {
        outbox.append(new EventEnvelope(UUID.randomUUID(), type, 1, "PRODUCTION_TICKET", t.id(), t.storeId(),
                Instant.now(), null, null, payload(t, i, type)), route);
    }

    private ProductionTicketResponse complete(ApiIdempotencyRecord c, ProductionTicketResponse r) {
        try {
            c.complete(200, json.writeValueAsString(r));
            return r;
        } catch (Exception e) {
            throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot store response");
        }
    }

    private ProductionTicketResponse replay(ApiIdempotencyRecord c) {
        try {
            return json.readValue(c.responseBody(), ProductionTicketResponse.class);
        } catch (Exception e) {
            throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot replay response");
        }
    }
}
