package com.smartcoffee.modules.payment.application;

import com.smartcoffee.modules.inventory.application.InventoryReservationService;
import com.smartcoffee.modules.inventory.persistence.InventoryReservationRepository;
import com.smartcoffee.modules.payment.persistence.PaymentRepository;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentExpirationService {
    private final PaymentRepository payments;
    private final PaymentOrderPort orders;
    private final InventoryReservationRepository reservations;
    private final InventoryReservationService inventory;

    public PaymentExpirationService(PaymentRepository p, PaymentOrderPort o, InventoryReservationRepository r,
            InventoryReservationService i) {
        payments = p;
        orders = o;
        reservations = r;
        inventory = i;
    }

    @Scheduled(fixedDelayString = "${app.payment.expiration-poll-ms:60000}")
    @Transactional
    public void run() {
        for (var id : payments.expired(Instant.now(), PageRequest.of(0, 100))) {
            var p = payments.lock(id).orElseThrow();
            if (p.expiresAt() != null && !p.expiresAt().isAfter(Instant.now())) {
                p.expired();
                orders.expire(p.orderId());
                reservations.findByOrderId(p.orderId())
                        .filter(r -> r.status() == com.smartcoffee.modules.inventory.domain.ReservationStatus.ACTIVE)
                        .ifPresent(r -> inventory.release(r.id()));
            }
        }
    }
}
