package com.example.receipts.domain;

import java.util.List;

public final class CommerceOrder {
    public enum OrderStatus {
        CHECKED_OUT,
        PAID,
        CANCELLED
    }

    private final String orderId;
    private final String customerEmail;
    private final String customerName;
    private final List<LineItem> items;
    private final OrderStatus orderStatus;
    private final FulfillmentStatus fulfillmentStatus;

    public CommerceOrder(
            String orderId,
            String customerEmail,
            String customerName,
            List<LineItem> items,
            OrderStatus orderStatus,
            FulfillmentStatus fulfillmentStatus
    ) {
        this.orderId = orderId;
        this.customerEmail = customerEmail;
        this.customerName = customerName;
        this.items = List.copyOf(items);
        this.orderStatus = orderStatus;
        this.fulfillmentStatus = fulfillmentStatus;
    }

    public String orderId() {
        return orderId;
    }

    public String customerEmail() {
        return customerEmail;
    }

    public String customerName() {
        return customerName;
    }

    public List<LineItem> items() {
        return items;
    }

    public OrderStatus orderStatus() {
        return orderStatus;
    }

    public FulfillmentStatus fulfillmentStatus() {
        return fulfillmentStatus;
    }

    public int totalCents() {
        int total = 0;
        for (LineItem item : items) {
            total += item.lineTotalCents();
        }
        return total;
    }
}
