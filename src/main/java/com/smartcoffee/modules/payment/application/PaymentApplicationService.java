package com.smartcoffee.modules.payment.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcoffee.common.exception.*;
import com.smartcoffee.infrastructure.idempotency.*;
import com.smartcoffee.infrastructure.messaging.*;
import com.smartcoffee.infrastructure.messaging.outbox.OutboxEventWriter;
import com.smartcoffee.infrastructure.payment.PaymentGateway;

import com.smartcoffee.modules.payment.api.*;
import com.smartcoffee.modules.payment.domain.*;
import com.smartcoffee.modules.payment.persistence.*;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentApplicationService {
    private final PaymentRepository payments;
    private final PaymentMethodRepository methods;
    private final PaymentOrderPort orders;
    private final List<PaymentGateway> gateways;
    private final PaymentMapper mapper;
    private final ReceiptService receipts;
    private final IdempotencyService idem;
    private final CanonicalRequestHasher hasher;
    private final OutboxEventWriter outbox;
    private final ObjectMapper json;

    public PaymentApplicationService(PaymentRepository p, PaymentMethodRepository m, PaymentOrderPort o,
            List<PaymentGateway> g, PaymentMapper map, ReceiptService r, IdempotencyService i, CanonicalRequestHasher h,
            OutboxEventWriter out, ObjectMapper j) {
        payments = p;
        methods = m;
        orders = o;
        gateways = g;
        mapper = map;
        receipts = r;
        idem = i;
        hasher = h;
        outbox = out;
        json = j;
    }

    @Transactional
    public PaymentResponse cash(UUID user, UUID key, CashPaymentRequest req) {
        var claim = idem.claim("PAYMENT_CASH", "USER", user, key, hasher.hash(req), Duration.ofDays(30));
        if (claim.status() == IdempotencyStatus.COMPLETED)
            return replay(claim);
        var order = orders.loadOwned(req.orderId(), user);
        if (!order.storeId().equals(req.storeId()))
            throw new ConflictException("STORE_MISMATCH", "Order belongs to another store");
        if (payments.existsByOrderIdAndStatus(order.orderId(), PaymentStatus.PAID))
            throw new ConflictException("ORDER_ALREADY_PAID", "Order already paid");
        BigDecimal settlement = convert(req.amountReceived(), req.tenderCurrency(), order.currency(),
                req.exchangeRate());
        if (settlement.compareTo(order.total()) < 0)
            throw new ConflictException("INSUFFICIENT_CASH_RECEIVED", "Cash received is insufficient");
        var method = method("CASH");
        var p = payments.save(Payment.pending(order.orderId(), order.storeId(), method.id(), order.currency(),
                order.total(), Instant.now().plusSeconds(60)));
        p.paid(settlement, settlement.subtract(order.total()).setScale(4, RoundingMode.HALF_UP));
        orders.confirm(order.orderId(), user);
        receipts.request(order, p);
        events(order, p);
        return complete(claim, mapper.response(p, method.code(), null, false));
    }

    @Transactional
    public PaymentResponse createKhqr(UUID user, UUID key, KhqrPaymentRequest req) {
        var claim = idem.claim("PAYMENT_KHQR_CREATE", "USER", user, key, hasher.hash(req), Duration.ofDays(7));
        if (claim.status() == IdempotencyStatus.COMPLETED)
            return replay(claim);
        var order = orders.loadOwned(req.orderId(), user);
        if (payments.existsByOrderIdAndStatus(order.orderId(), PaymentStatus.PAID))
            throw new ConflictException("ORDER_ALREADY_PAID", "Order already paid");
        var method = method("KHQR");
        var p = payments.save(Payment.pending(order.orderId(), order.storeId(), method.id(), order.currency(),
                order.total(), Instant.now().plus(15, ChronoUnit.MINUTES)));
        PaymentGateway gateway = gateway("KHQR");
        PaymentGateway.PaymentInitiation init = gateway.initiate(p.id(), p.amount(), p.currency());
        p.processing(gateway.code(), init.providerReference());
        return complete(claim, mapper.response(p, method.code(), init.qrPayload(), false));
    }

    @Transactional
    public PaymentResponse verifyKhqr(UUID user, UUID paymentId) {
        var p = payments.lock(paymentId).orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        var order = orders.loadOwned(p.orderId(), user);
        if (p.status() == PaymentStatus.PAID)
            return mapper.response(p, "KHQR", null, false);
        var result = gateway("KHQR").verify(p.providerReference());
        if (!result.paid()) {
            p.failed("PROVIDER_REJECTED");
            failureEvent(order, p);
            return mapper.response(p, "KHQR", null, false);
        }
        if (payments.existsByOrderIdAndStatus(p.orderId(), PaymentStatus.PAID))
            throw new ConflictException("ORDER_ALREADY_PAID", "Order already paid");
        p.paid(p.amount(), BigDecimal.ZERO);
        orders.confirm(p.orderId(), user);
        receipts.request(order, p);
        events(order, p);
        return mapper.response(p, "KHQR", null, false);
    }

    private BigDecimal convert(BigDecimal received, String tender, String settlement, BigDecimal rate) {
        if (tender.equalsIgnoreCase(settlement))
            return received;
        if (rate == null || rate.signum() <= 0)
            throw new ValidationException("Exchange rate is required");
        return received.multiply(rate).setScale(4, RoundingMode.HALF_UP);
    }

    private PaymentMethod method(String code) {
        return methods.findByCodeAndActiveTrue(code).orElseThrow(
                () -> new InfrastructureException("PAYMENT_METHOD_UNAVAILABLE", "Payment method unavailable"));
    }

    private PaymentGateway gateway(String code) {
        return gateways.stream().filter(g -> g.code().equalsIgnoreCase(code)).findFirst().orElseThrow(
                () -> new InfrastructureException("PAYMENT_GATEWAY_UNAVAILABLE", "Payment gateway unavailable"));
    }

    private void events(PaymentOrderPort.OrderPaymentView o, Payment p) {
        var payload = json.createObjectNode().put("paymentId", p.id().toString()).put("orderId", p.orderId().toString())
                .put("storeId", p.storeId().toString()).put("amount", p.amount().toPlainString())
                .put("currency", p.currency());
        outbox.append(new EventEnvelope(UUID.randomUUID(), EventTypes.PAYMENT_COMPLETED, 1, "PAYMENT", p.id(),
                p.storeId(), Instant.now(), null, null, payload), "payment.completed.v1");
        outbox.append(new EventEnvelope(UUID.randomUUID(), "ReceiptRequested", 1, "PAYMENT", p.id(), p.storeId(),
                Instant.now(), null, null, payload), "receipt.requested.v1");
    }

    private void failureEvent(PaymentOrderPort.OrderPaymentView o, Payment p) {
        var payload = json.createObjectNode().put("paymentId", p.id().toString()).put("orderId", p.orderId().toString())
                .put("failureCode", p.failureCode());
        outbox.append(new EventEnvelope(UUID.randomUUID(), "PaymentFailed", 1, "PAYMENT", p.id(), p.storeId(),
                Instant.now(), null, null, payload), "payment.failed.v1");
    }

    private PaymentResponse complete(ApiIdempotencyRecord c, PaymentResponse r) {
        try {
            c.complete(200, json.writeValueAsString(r));
            return r;
        } catch (Exception e) {
            throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot store response");
        }
    }

    private PaymentResponse replay(ApiIdempotencyRecord c) {
        try {
            return json.readValue(c.responseBody(), PaymentResponse.class);
        } catch (Exception e) {
            throw new InfrastructureException("IDEMPOTENCY_RESPONSE_ERROR", "Cannot replay response");
        }
    }
}
