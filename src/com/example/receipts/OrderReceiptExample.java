package com.example.receipts;

import com.example.receipts.config.ReceiptServiceConfig;
import com.example.receipts.domain.CommerceOrder;
import com.example.receipts.domain.FulfillmentStatus;
import com.example.receipts.domain.LineItem;
import com.example.receipts.service.OrderReceiptService;
import java.util.List;

public class OrderReceiptExample {
    public static void main(String[] args) {
        String to = System.getenv("DEMO_EMAIL_TO");
        if (to == null || to.isBlank()) {
            throw new IllegalStateException("DEMO_EMAIL_TO is required");
        }

        CommerceOrder order = new CommerceOrder(
                "course-order-1001",
                to,
                "Ada Lovelace",
                List.of(
                        new LineItem("Java Testing Workbook", 1, 2900),
                        new LineItem("Spring Study Cards", 1, 1900)
                ),
                CommerceOrder.OrderStatus.PAID,
                FulfillmentStatus.FULFILLED
        );

        OrderReceiptService service = ReceiptServiceConfig.create();
        OrderReceiptService.ReceiptDispatchResult result = service.sendFulfilledOrderReceipt(order);
        System.out.println("Receipt sent for order " + result.orderId() + " with message id " + result.messageId());
    }
}
