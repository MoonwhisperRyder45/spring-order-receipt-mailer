package com.example.receipts.config;

import com.example.receipts.infra.InfraiClient;
import com.example.receipts.infra.InfraiReceiptSender;
import com.example.receipts.service.OrderReceiptService;
import com.example.receipts.service.ReceiptPdfRenderer;
import com.example.receipts.service.OrderReceiptPolicy;

public final class ReceiptServiceConfig {
    private ReceiptServiceConfig() {
    }

    public static OrderReceiptService create() {
        String apiKey = System.getenv("INFRAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("INFRAI_API_KEY is required");
        }

        InfraiClient infrai = new InfraiClient(apiKey);
        return new OrderReceiptService(
                new OrderReceiptPolicy(),
                new ReceiptPdfRenderer(),
                new InfraiReceiptSender(infrai)
        );
    }
}
