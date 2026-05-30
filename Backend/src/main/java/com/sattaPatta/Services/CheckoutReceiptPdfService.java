package com.sattaPatta.Services;

import com.sattaPatta.Services.CartCheckoutService.CheckoutReceiptLine;
import com.sattaPatta.Services.CartCheckoutService.CheckoutReceiptView;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class CheckoutReceiptPdfService {

    public byte[] generate(CheckoutReceiptView receipt) {
        StringBuilder content = new StringBuilder();

        line(content, 50, 800, 18, true, "SattaPatta");
        line(content, 50, 778, 10, false, "Community thrift marketplace");
        line(content, 380, 800, 11, true, "Invoice " + receipt.receiptNumber());
        line(content, 380, 782, 10, false, "Issue date: " + receipt.paidAtDisplay());
        rule(content, 50, 755, 495);

        line(content, 50, 725, 13, false, "Paid Receipt");
        line(content, 50, 700, 22, true, "Thank you for your purchase.");
        line(content, 440, 712, 12, true, receipt.paymentStatus());

        int y = 660;
        line(content, 50, y, 11, true, "BILL TO");
        line(content, 50, y - 18, 11, true, receipt.customerName());
        line(content, 50, y - 34, 10, false, receipt.customerPhone());
        line(content, 50, y - 50, 10, false, receipt.deliveryAddress());
        if (receipt.deliveryNote() != null && !receipt.deliveryNote().isBlank()) {
            line(content, 50, y - 66, 10, false, receipt.deliveryNote());
        }

        line(content, 230, y, 11, true, "DETAILS");
        line(content, 230, y - 18, 11, true, "Checkout purchase");
        line(content, 230, y - 34, 10, false, receipt.items().size() + " item(s) from SattaPatta");
        for (String wrapped : wrap("Receipt " + receipt.receiptNumber(), 32)) {
            line(content, 230, y - 50, 10, false, wrapped);
            y -= 14;
        }

        y = 660;
        line(content, 405, y, 11, true, "PAYMENT");
        line(content, 405, y - 18, 11, true, receipt.paymentMethodDisplay());
        line(content, 405, y - 34, 10, false, blankFallback(receipt.paymentReference(), "Reference unavailable"));
        line(content, 405, y - 50, 10, false, receipt.paidAtDisplay());

        rule(content, 50, 570, 495);
        line(content, 50, 548, 11, true, "ITEM");
        line(content, 330, 548, 11, true, "QTY");
        line(content, 405, 548, 11, true, "PRICE");
        line(content, 490, 548, 11, true, "AMOUNT");
        rule(content, 50, 535, 495);

        int rowY = 512;
        for (CheckoutReceiptLine item : receipt.items()) {
            if (rowY < 155) {
                line(content, 50, rowY, 10, false, "Additional purchased items are included in your online receipt.");
                rowY -= 22;
                break;
            }

            line(content, 50, rowY, 11, true, item.itemName());
            line(content, 50, rowY - 16, 9, false, blankFallback(item.category(), "Thrift Find"));
            line(content, 50, rowY - 31, 9, false, "Sold by " + item.sellerName());
            line(content, 340, rowY, 10, false, "1");
            line(content, 400, rowY, 10, false, item.amountDisplay());
            line(content, 490, rowY, 10, false, item.amountDisplay());
            rule(content, 50, rowY - 48, 495);
            rowY -= 66;
        }

        line(content, 365, 132, 11, false, "Sub total");
        line(content, 475, 132, 11, true, receipt.totalAmountDisplay());
        line(content, 365, 110, 11, false, "Tax");
        line(content, 500, 110, 11, true, "NPR 0");
        rule(content, 365, 96, 180);
        line(content, 365, 76, 13, true, "Total Paid");
        line(content, 475, 76, 13, true, receipt.totalAmountDisplay());

        line(content, 50, 42, 10, true, "Need help with this order?");
        line(content, 50, 27, 9, false, "Contact SattaPatta support with your receipt number.");

        return buildPdf(content.toString());
    }

    public String fileName(CheckoutReceiptView receipt) {
        String safeReceiptNumber = receipt.receiptNumber().replaceAll("[^A-Za-z0-9._-]", "-");
        return "sattapatta-receipt-" + safeReceiptNumber + ".pdf";
    }

    private byte[] buildPdf(String content) {
        List<byte[]> objects = List.of(
                bytes("<< /Type /Catalog /Pages 2 0 R >>"),
                bytes("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"),
                bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>"),
                bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"),
                bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>"),
                bytes("<< /Length " + bytes(content).length + " >>\nstream\n" + content + "endstream")
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, "%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            offsets.add(out.size());
            write(out, (i + 1) + " 0 obj\n");
            write(out, objects.get(i));
            write(out, "\nendobj\n");
        }

        int xrefOffset = out.size();
        write(out, "xref\n0 " + (objects.size() + 1) + "\n");
        write(out, "0000000000 65535 f \n");
        for (Integer offset : offsets) {
            write(out, String.format("%010d 00000 n \n", offset));
        }
        write(out, "trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\n");
        write(out, "startxref\n" + xrefOffset + "\n%%EOF");
        return out.toByteArray();
    }

    private void line(StringBuilder content, int x, int y, int size, boolean bold, String text) {
        content.append("BT /").append(bold ? "F2" : "F1").append(" ").append(size)
                .append(" Tf ").append(x).append(" ").append(y).append(" Td (")
                .append(escapePdfText(text)).append(") Tj ET\n");
    }

    private void rule(StringBuilder content, int x, int y, int width) {
        content.append(x).append(" ").append(y).append(" m ")
                .append(x + width).append(" ").append(y).append(" l S\n");
    }

    private List<String> wrap(String text, int maxLength) {
        List<String> lines = new ArrayList<>();
        String[] words = blankFallback(text, "").split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            if (!line.isEmpty() && line.length() + word.length() + 1 > maxLength) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) {
                line.append(" ");
            }
            line.append(word);
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private String blankFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String escapePdfText(String text) {
        return blankFallback(text, "")
                .replaceAll("[^\\x20-\\x7E]", "")
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.ISO_8859_1);
    }

    private void write(ByteArrayOutputStream out, String value) {
        write(out, bytes(value));
    }

    private void write(ByteArrayOutputStream out, byte[] value) {
        out.write(value, 0, value.length);
    }
}
