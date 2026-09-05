package com.smartcoffee.modules.payment.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcoffee.common.exception.InfrastructureException;
import com.smartcoffee.modules.payment.domain.Receipt;
import com.smartcoffee.modules.payment.persistence.ReceiptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiptService {
    private final ReceiptRepository receipts;
    private final ObjectMapper json;

    public ReceiptService(ReceiptRepository r, ObjectMapper j) {
        receipts = r;
        json = j;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Receipt request(PaymentOrderPort.OrderPaymentView o, com.smartcoffee.modules.payment.domain.Payment p) {
        try {
            return receipts.findByPaymentId(p.id())
                    .orElseGet(() -> receipts.save(Receipt.pending(p.id(), o.orderId(), o.storeId(),
                            json.createObjectNode().put("orderNumber", o.orderNumber())
                                    .put("paymentReference", p.reference()).put("amount", p.amount().toPlainString())
                                    .put("currency", p.currency()).toString())));
        } catch (Exception e) {
            throw new InfrastructureException("RECEIPT_SNAPSHOT_FAILED", "Cannot create receipt snapshot");
        }
    }
}
