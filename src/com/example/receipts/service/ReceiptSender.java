package com.example.receipts.service;

import com.example.receipts.domain.CommerceOrder;

public interface ReceiptSender {
    SendResult sendReceipt(CommerceOrder order, byte[] pdfBytes);

    record SendResult(String messageId) {
    }
}
