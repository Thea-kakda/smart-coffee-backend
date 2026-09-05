package com.smartcoffee.modules.payment.application;

import com.smartcoffee.infrastructure.storage.ObjectStorageService;
import com.smartcoffee.modules.payment.persistence.ReceiptRepository;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiptProcessor {

    private final ReceiptRepository receipts;
    private final ReceiptDocumentRenderer renderer;
    private final ObjectStorageService storage;
    private final String bucket;

    public ReceiptProcessor(
            ReceiptRepository receipts,
            ReceiptDocumentRenderer renderer,
            ObjectStorageService storage,
            @Value("${app.receipt.bucket:receipts}") String bucket) {

        this.receipts = receipts;
        this.renderer = renderer;
        this.storage = storage;
        this.bucket = bucket;
    }

    @Transactional
    public void process(UUID receiptId) {
        var receipt = receipts.findById(receiptId)
                .orElseThrow();

        byte[] bytes = renderer.render(receipt.snapshot());

        String objectKey =
                "receipts/" + receiptId + ".txt";

        storage.upload(
                bucket,
                objectKey,
                "text/plain",
                bytes.length,
                new ByteArrayInputStream(bytes));

        receipt.issued(objectKey);
    }
}