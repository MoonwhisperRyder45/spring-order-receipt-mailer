package com.example.receipts.service;

import com.example.receipts.domain.CommerceOrder;
import com.example.receipts.domain.FulfillmentStatus;

public final class OrderReceiptPolicy {
    public boolean shouldSendReceipt(CommerceOrder order) {
        return order.orderStatus() == CommerceOrder.OrderStatus.PAID
                && order.fulfillmentStatus() == FulfillmentStatus.FULFILLED;
    }
}
