package com.example.receipts.domain;

public final class LineItem {
    private final String title;
    private final int quantity;
    private final int unitPriceCents;

    public LineItem(String title, int quantity, int unitPriceCents) {
        this.title = title;
        this.quantity = quantity;
        this.unitPriceCents = unitPriceCents;
    }

    public String title() {
        return title;
    }

    public int quantity() {
        return quantity;
    }

    public int unitPriceCents() {
        return unitPriceCents;
    }

    public int lineTotalCents() {
        return quantity * unitPriceCents;
    }
}
