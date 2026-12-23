package com.example.receipts.infra;

import com.example.receipts.domain.CommerceOrder;
import com.example.receipts.service.ReceiptSender;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class InfraiReceiptSender implements ReceiptSender {
    private final InfraiClient infrai;

    public InfraiReceiptSender(InfraiClient infrai) {
        this.infrai = infrai;
    }

    @Override
    public SendResult sendReceipt(CommerceOrder order, byte[] pdfBytes) {
        String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);
        String subject = "Your receipt for order " + order.orderId();
        String html = "<html><body>"
                + "<h1>Your order is fulfilled</h1>"
                + "<p>Hi " + escape(order.customerName()) + ",</p>"
                + "<p>Your order <strong>" + escape(order.orderId()) + "</strong> is ready.</p>"
                + "<p>Total: <strong>$" + cents(order.totalCents()) + "</strong></p>"
                + "<p>Receipt PDF: <a download=\"receipt-" + escape(order.orderId()) + ".pdf\" href=\"data:application/pdf;base64," + base64Pdf + "\">download receipt</a></p>"
                + "</body></html>";

        String payload = "{"
                + "\"to\":\"" + json(order.customerEmail()) + "\"," 
                + "\"subject\":\"" + json(subject) + "\"," 
                + "\"html\":\"" + json(html) + "\""
                + "}";

        InfraiClient.SendEmailData data = infrai.email.send(payload, "receipt-" + order.orderId());
        return new SendResult(data.messageId());
    }

    private static String cents(int amountCents) {
        return String.format("%.2f", amountCents / 100.0);
    }

    private static String json(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
