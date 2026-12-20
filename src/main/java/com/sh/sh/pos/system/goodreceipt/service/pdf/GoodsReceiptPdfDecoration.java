
package com.sh.sh.pos.system.goodreceipt.service.pdf;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;

import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLabels;

@Component
public class GoodsReceiptPdfDecoration {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");

    private static final DeviceRgb STAMP_GREEN =
            new DeviceRgb(21, 128, 61);

    private static final DeviceRgb FOOTER_GRAY =
            new DeviceRgb(130, 130, 130);

    private static final float STAMP_WIDTH = 190f;
    private static final float STAMP_HEIGHT = 100f;

    /**
     * Draws a completed stamp on every page.
     */
    public void drawCompletedStamp(
            PdfDocument pdf,
            GoodsReceipt receipt,
            String brand,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        if (pdf == null || receipt == null || labels == null) {
            throw new IllegalArgumentException(
                    "PDF, receipt and labels are required"
            );
        }

        if (pdf.getNumberOfPages() == 0) {
            return;
        }

        String safeBrand = (brand == null || brand.isBlank())
                ? "SH-POS"
                : brand.trim().toUpperCase();

        String date = receipt.getReceivedDate() != null
                ? receipt.getReceivedDate().format(DATE_FMT)
                : LocalDate.now().format(DATE_FMT);

        for (int page = 1; page <= pdf.getNumberOfPages(); page++) {

            Rectangle pageRect = pdf.getPage(page).getPageSize();

            PdfCanvas canvas = new PdfCanvas(pdf.getPage(page));

            drawStampOnPage(
                    pageRect,
                    canvas,
                    safeBrand,
                    date,
                    bold,
                    normal,
                    labels
            );
        }
    }

    private void drawStampOnPage(
            Rectangle pageRect,
            PdfCanvas pdfCanvas,
            String brand,
            String date,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        float x = (pageRect.getWidth() - STAMP_WIDTH) / 2f;
        float y = (pageRect.getHeight() - STAMP_HEIGHT) / 2f;

        // Draw stamp border.
        PdfExtGState borderState = new PdfExtGState()
                .setFillOpacity(0f)
                .setStrokeOpacity(0.20f);

        pdfCanvas.saveState()
                .setExtGState(borderState)
                .setStrokeColor(STAMP_GREEN)
                .setLineWidth(3f);

        pdfCanvas.rectangle(
                x,
                y,
                STAMP_WIDTH,
                STAMP_HEIGHT
        ).stroke();

        pdfCanvas.setLineWidth(1f)
                .rectangle(
                        x + 4,
                        y + 4,
                        STAMP_WIDTH - 8,
                        STAMP_HEIGHT - 8
                ).stroke();

        pdfCanvas.restoreState();

        // Draw stamp text.
        PdfExtGState textState = new PdfExtGState()
                .setFillOpacity(0.22f);

        pdfCanvas.saveState()
                .setExtGState(textState);

        drawFixedText(
                pdfCanvas,
                pageRect,
                brand,
                bold,
                8f,
                STAMP_GREEN,
                x,
                y + 76f,
                STAMP_WIDTH
        );

        drawFixedText(
                pdfCanvas,
                pageRect,
                labels.completed(),
                bold,
                10f,
                STAMP_GREEN,
                x,
                y + 48f,
                STAMP_WIDTH
        );

        drawFixedText(
                pdfCanvas,
                pageRect,
                labels.receivedDate() + " : " + date,
                normal,
                7f,
                STAMP_GREEN,
                x,
                y + 25f,
                STAMP_WIDTH
        );

        pdfCanvas.restoreState();
    }

    /**
     * Adds a localized footer to every page.
     */
    public void addFooter(
            PdfDocument pdf,
            PdfFont normal,
            PdfLabels labels
    ) {
        if (pdf == null || labels == null) {
            throw new IllegalArgumentException(
                    "PDF and labels are required"
            );
        }

        int pageCount = pdf.getNumberOfPages();

        if (pageCount == 0) {
            return;
        }

        String generatedAt = LocalDateTime.now()
                .format(DATETIME_FMT);

        String generatedLabel = labels.generated() + " : " + generatedAt;

        for (int page = 1; page <= pageCount; page++) {

            Rectangle pageSize = pdf.getPage(page).getPageSize();

            PdfCanvas canvas = new PdfCanvas(pdf.getPage(page));

            String footer = generatedLabel
                    + "   |   "
                    + labels.page()
                    + " "
                    + page
                    + " / "
                    + pageCount;

            drawFixedText(
                    canvas,
                    pageSize,
                    footer,
                    normal,
                    6.5f,
                    FOOTER_GRAY,
                    0,
                    14,
                    pageSize.getWidth()
            );
        }
    }

    /**
     * Draws centered text at a fixed position.
     */
    private void drawFixedText(
            PdfCanvas pdfCanvas,
            Rectangle pageRect,
            String value,
            PdfFont font,
            float fontSize,
            Color color,
            float x,
            float y,
            float width
    ) {
        Canvas canvas = new Canvas(pdfCanvas, pageRect);

        canvas.add(
                new Paragraph(value == null ? "" : value)
                        .setFont(font)
                        .setFontSize(fontSize)
                        .setFontColor(color)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFixedPosition(x, y, width)
                        .setMargin(0)
        );

        canvas.close();
    }
}
