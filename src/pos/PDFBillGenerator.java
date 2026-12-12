package pos;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class PDFBillGenerator {
    private static final float PAGE_WIDTH = (float)(105.0 / 25.4 * 72.0);
    public void generate(Sale sale, java.io.File output) throws IOException {
        if (sale.getItems().isEmpty()) throw new IOException("Cannot generate a bill with no items.");
        float pageHeight = Math.max(300f, 230f + sale.getItems().size() * 38f);
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(PAGE_WIDTH, pageHeight));
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float x = 18, y = pageHeight - 28;
                y = line(cs, "SARAVANA STORE", x, y, 14, true) - 18;
                y = line(cs, "No. 25, Main Street, Colombo", x, y, 7, false) - 10;
                y = line(cs, "Tel: 011-2345678", x, y, 7, false) - 16;
                y = line(cs, "RECEIPT  |  BILL: " + sale.getTransactionNumber(), x, y, 8, true) - 12;
                y = line(cs, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), x, y, 7, false) - 18;
                y = line(cs, "ITEM                 QTY    PRICE      TOTAL", x, y, 7, true) - 10;
                cs.moveTo(x, y); cs.lineTo(PAGE_WIDTH - x, y); cs.stroke(); y -= 14;
                for (BillItem item : sale.getItems()) {
                    String name = item.getProduct().getProductName();
                    if (name.length() > 18) name = name.substring(0, 18);
                    y = line(cs, String.format("%-18s %3d %8.2f %9.2f", name, item.getQuantity(), item.getProduct().getUnitPrice(), item.getLineTotal()), x, y, 6, false) - 12;
                }
                cs.moveTo(x, y); cs.lineTo(PAGE_WIDTH - x, y); cs.stroke(); y -= 18;
                y = line(cs, String.format("SUBTOTAL: Rs. %.2f", sale.getSubtotal()), x, y, 9, true) - 18;
                y = line(cs, String.format("TOTAL PAYABLE: Rs. %.2f", sale.getSubtotal()), x, y, 10, true) - 24;
                line(cs, "Thank you for shopping with us!", x, y, 8, false);
            }
            doc.save(output);
        }
    }
    private float line(PDPageContentStream cs, String text, float x, float y, int size, boolean bold) throws IOException {
        cs.beginText(); cs.setFont(new PDType1Font(bold?Standard14Fonts.FontName.HELVETICA_BOLD : Standard14Fonts.FontName.HELVETICA),size);
        cs.newLineAtOffset(x, y); cs.showText(text); cs.endText(); return y;
    }
}

