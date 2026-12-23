package com.example.receipts.service;

import com.example.receipts.domain.CommerceOrder;

public final class OrderReceiptService {
    private final OrderReceiptPolicy policy;
    private final ReceiptPdfRenderer pdfRenderer;
    private final ReceiptSender receiptSender;

    public OrderReceiptService(OrderReceiptPolicy policy, ReceiptPdfRenderer pdfRenderer, ReceiptSender receiptSender) {
        this.policy = policy;
        this.pdfRenderer = pdfRenderer;
        this.receiptSender = receiptSender;
    }

    public ReceiptDispatchResult sendFulfilledOrderReceipt(CommerceOrder order) {
        if (!policy.shouldSendReceipt(order)) {
            throw new IllegalStateException("Order is not ready for a receipt");
        }
        byte[] pdf = pdfRenderer.render(order);
        ReceiptSender.SendResult result = receiptSender.sendReceipt(order, pdf);
        return new ReceiptDispatchResult(order.orderId(), result.messageId());
    }

    public record ReceiptDispatchResult(String orderId, String messageId) {
    }
}
