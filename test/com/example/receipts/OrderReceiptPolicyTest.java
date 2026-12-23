package com.example.receipts;

import com.example.receipts.domain.CommerceOrder;
import com.example.receipts.domain.FulfillmentStatus;
import com.example.receipts.domain.LineItem;
import com.example.receipts.service.OrderReceiptPolicy;
import java.util.List;

public class OrderReceiptPolicyTest {
    public static void main(String[] args) {
        OrderReceiptPolicy policy = new OrderReceiptPolicy();

        CommerceOrder paidButPending = new CommerceOrder(
                "order-1",
                "learner@example.com",
                "Learner One",
                List.of(new LineItem("Course Notes", 1, 1200)),
                CommerceOrder.OrderStatus.PAID,
                FulfillmentStatus.PENDING
        );

        CommerceOrder paidAndFulfilled = new CommerceOrder(
                "order-2",
                "learner@example.com",
                "Learner One",
                List.of(new LineItem("Course Notes", 1, 1200)),
                CommerceOrder.OrderStatus.PAID,
                FulfillmentStatus.FULFILLED
        );

        assertFalse(policy.shouldSendReceipt(paidButPending), "paid but pending fulfillment should not send a receipt");
        assertTrue(policy.shouldSendReceipt(paidAndFulfilled), "paid and fulfilled should send a receipt");
        System.out.println("OrderReceiptPolicyTest passed");
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean value, String message) {
        if (value) {
            throw new AssertionError(message);
        }
    }
}
