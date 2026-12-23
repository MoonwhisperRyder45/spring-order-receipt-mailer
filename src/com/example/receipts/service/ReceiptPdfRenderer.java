package com.example.receipts.service;

import com.example.receipts.domain.CommerceOrder;
import com.example.receipts.domain.LineItem;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class ReceiptPdfRenderer {
    public byte[] render(CommerceOrder order) {
        StringBuilder lines = new StringBuilder();
        lines.append("BT\n");
        lines.append("/F1 16 Tf\n50 760 Td\n");
        lines.append("(Receipt for order ").append(pdf(order.orderId())).append(") Tj\n");
        lines.append("0 -24 Td\n/F1 12 Tf\n");
        lines.append("(Customer: ").append(pdf(order.customerName())).append(") Tj\n");
        lines.append("0 -18 Td\n");
        lines.append("(Email: ").append(pdf(order.customerEmail())).append(") Tj\n");
        for (LineItem item : order.items()) {
            lines.append("0 -18 Td\n");
            lines.append("(")
                    .append(pdf(item.title()))
                    .append(" x")
                    .append(item.quantity())
                    .append("  $")
                    .append(String.format("%.2f", item.lineTotalCents() / 100.0))
                    .append(") Tj\n");
        }
        lines.append("0 -24 Td\n");
        lines.append("(Total: $").append(String.format("%.2f", order.totalCents() / 100.0)).append(") Tj\n");
        lines.append("ET");

        String stream = lines.toString();
        byte[] streamBytes = stream.getBytes(StandardCharsets.US_ASCII);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, "%PDF-1.4\n");
        int xref1 = out.size();
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        int xref2 = out.size();
        write(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        int xref3 = out.size();
        write(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");
        int xref4 = out.size();
        write(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");
        int xref5 = out.size();
        write(out, "5 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        out.writeBytes(streamBytes);
        write(out, "\nendstream\nendobj\n");
        int xref = out.size();
        write(out, "xref\n0 6\n");
        write(out, "0000000000 65535 f \n");
        write(out, String.format("%010d 00000 n \n", xref1));
        write(out, String.format("%010d 00000 n \n", xref2));
        write(out, String.format("%010d 00000 n \n", xref3));
        write(out, String.format("%010d 00000 n \n", xref4));
        write(out, String.format("%010d 00000 n \n", xref5));
        write(out, "trailer\n<< /Root 1 0 R /Size 6 >>\nstartxref\n" + xref + "\n%%EOF");
        return out.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, String value) {
        out.writeBytes(value.getBytes(StandardCharsets.US_ASCII));
    }

    private static String pdf(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
