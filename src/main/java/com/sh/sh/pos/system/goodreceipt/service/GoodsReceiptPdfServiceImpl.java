
package com.sh.sh.pos.system.goodreceipt.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.exception.PdfGenerationException;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.repository.GoodsReceiptRepository;
import com.sh.sh.pos.system.goodreceipt.service.pdf.GoodsReceiptPdfFoBuilder;
import com.sh.sh.pos.system.goodreceipt.service.pdf.GoodsReceiptPdfTableBuilder;
import com.sh.sh.pos.system.goodreceipt.service.pdf.fop.FopPdfRenderer;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLanguage;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLanguageProvider;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLabels;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsReceiptPdfServiceImpl implements GoodsReceiptPdfService {

    private static final PdfLanguage DEFAULT_LANGUAGE =
            PdfLanguage.KHMER_ENGLISH;

    private static final DateTimeFormatter FOOTER_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");

    private static final String FONT_FAMILY = "NotoSansKhmer";

    private final GoodsReceiptRepository goodsReceiptRepository;
    private final GoodsReceiptPdfTableBuilder tableBuilder;
    private final GoodsReceiptPdfFoBuilder foBuilder;
    private final FopPdfRenderer fopPdfRenderer;
    private final PdfLanguageProvider languageProvider;

    // =========================================================
    // PUBLIC API
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public byte[] generatePdf(GoodsReceipt receipt) {
        return generatePdf(receipt, DEFAULT_LANGUAGE);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generatePdf(
            GoodsReceipt receipt,
            PdfLanguage language
    ) {

        if (receipt == null || receipt.getId() == null) {
            throw new IllegalArgumentException(
                    "A valid goods receipt is required"
            );
        }

        return generatePdfById(receipt.getId(), language);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generatePdfById(
            Long id,
            PdfLanguage language
    ) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "A valid goods receipt ID is required"
            );
        }

        GoodsReceipt receipt = goodsReceiptRepository
                .findWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Goods receipt not found with ID: " + id
                ));

        return generateLoadedReceiptPdf(receipt, language);
    }

    // =========================================================
    // PDF GENERATION
    // =========================================================

    private byte[] generateLoadedReceiptPdf(
            GoodsReceipt receipt,
            PdfLanguage language
    ) {

        Objects.requireNonNull(
                receipt,
                "Goods receipt is required"
        );

        PdfLanguage selectedLanguage =
                language != null ? language : DEFAULT_LANGUAGE;

        String grnNumber = receipt.getGrnNumber();


        log.info(
                "Starting Goods Receipt PDF generation: grnNumber={}, language={}",
                grnNumber,
                selectedLanguage
        );

        try {

            // 1. Resolve translations.
            PdfLabels labels =
                    languageProvider.getGoodsReceiptLabels(selectedLanguage);

            Objects.requireNonNull(
                    labels,
                    "PDF labels must not be null"
            );

            // 2. Build items table.
            String itemsFo = tableBuilder.buildItemsTable(
                    receipt,
                    labels
            );

            // 3. Build totals section.
            String totalsFo = tableBuilder.buildTotals(
                    receipt,
                    labels
            );

            // 4. Build complete XSL-FO document.
            String foContent = buildDocument(
                    receipt,
                    labels,
                    itemsFo,
                    totalsFo
            );

            if (foContent == null || foContent.isBlank()) {
                throw new IllegalStateException(
                        "Generated XSL-FO document is empty"
                );
            }

            // 5. Save generated XSL-FO temporarily for debugging.
            try {
                java.nio.file.Files.writeString(
                        java.nio.file.Path.of("/tmp/goods-receipt-debug.fo"),
                        foContent,
                        java.nio.charset.StandardCharsets.UTF_8
                );

                log.info(
                        "Generated XSL-FO saved to /tmp/goods-receipt-debug.fo"
                );

            } catch (java.io.IOException e) {
                log.error("Failed to save debug XSL-FO file", e);
            }

// 6. Render PDF.
            byte[] pdfBytes = fopPdfRenderer.render(foContent);

            validatePdfOutput(pdfBytes);

            log.info(
                    "Goods Receipt PDF generated successfully: "
                            + "grnNumber={}, language={}, size={} bytes",
                    grnNumber,
                    selectedLanguage,
                    pdfBytes.length
            );

            return pdfBytes;

        } catch (PdfGenerationException e) {

            log.error(
                    "Goods Receipt PDF generation failed: grnNumber={}, language={}",
                    grnNumber,
                    selectedLanguage,
                    e
            );

            throw e;

        } catch (Exception e) {

            log.error(
                    "Unexpected error generating Goods Receipt PDF: "
                            + "grnNumber={}, language={}",
                    grnNumber,
                    selectedLanguage,
                    e
            );

            throw new PdfGenerationException(
                    "Failed to generate Goods Receipt PDF for GRN: "
                            + grnNumber,
                    e
            );
        }
    }

    // =========================================================
    // DOCUMENT BUILDER
    // =========================================================

    private String buildDocument(
            GoodsReceipt receipt,
            PdfLabels labels,
            String itemsFo,
            String totalsFo
    ) {

        String generatedAt = LocalDateTime.now()
                .format(FOOTER_DATE_FORMAT);

        String footer = buildFooter(labels, generatedAt);

        String completionStamp = buildCompletionStamp(
                receipt,
                labels
        );

        String supplierAndMeta =
                foBuilder.buildSupplierAndMeta(receipt, labels);

        String deliveryInfo =
                foBuilder.buildDeliveryInfo(receipt, labels);

        String title =
                foBuilder.buildTitle(receipt, labels);

        String statusBadge =
                foBuilder.buildStatusBadge(receipt, labels);

        String notes =
                foBuilder.buildNotes(receipt, labels);

        String signature =
                foBuilder.buildSignatureRow(labels);

        // StringBuilder avoids String.formatted() interpreting
        // percentage characters in XSL-FO attributes.
        StringBuilder xml = new StringBuilder(8192);

        xml.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <fo:root
                    xmlns:fo="http://www.w3.org/1999/XSL/Format">
                
                    <fo:layout-master-set>
                
                        <fo:simple-page-master
                            master-name="receipt"
                            page-height="210mm"
                            page-width="297mm"
                            margin-top="12mm"
                            margin-bottom="12mm"
                            margin-left="15mm"
                            margin-right="15mm">
                
                            <fo:region-body
                                margin-bottom="10mm"/>
                
                            <fo:region-after
                                extent="8mm"/>
                
                        </fo:simple-page-master>
                
                    </fo:layout-master-set>
                
                    <fo:page-sequence master-reference="receipt">
                
                        <fo:static-content
                            flow-name="xsl-region-after">
                
                            <fo:block
                                font-family="NotoSansKhmer"
                                font-size="7pt"
                                color="#828282"
                                text-align="center">
                """);

        append(xml, footer);

        xml.append("""
                            </fo:block>
                
                        </fo:static-content>
                
                        <fo:flow flow-name="xsl-region-body">
                """);

        append(xml, title);
        append(xml, statusBadge);
        append(xml, completionStamp);
        append(xml, supplierAndMeta);
        append(xml, deliveryInfo);
        append(xml, itemsFo);
        append(xml, totalsFo);
        append(xml, notes);
        append(xml, signature);

        xml.append("""
                            <fo:block id="document-end"/>
                
                        </fo:flow>
                
                    </fo:page-sequence>
                
                </fo:root>
                """);

        return xml.toString();
    }

    // =========================================================
    // FOOTER
    // =========================================================

    private String buildFooter(
            PdfLabels labels,
            String generatedAt
    ) {

        return new StringBuilder()
                .append(escapeFo(labels.generated()))
                .append(": ")
                .append(escapeFo(generatedAt))
                .append(" | ")
                .append(escapeFo(labels.page()))
                .append(" ")
                .append("<fo:page-number/>")
                .append(" / ")
                .append("<fo:page-number-citation ")
                .append("ref-id=\"document-end\"/>")
                .toString();
    }

    // =========================================================
    // COMPLETION STAMP
    // =========================================================

    private String buildCompletionStamp(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        if (receipt.getStatus() != GoodsReceiptStatus.COMPLETED) {
            return "";
        }

        StringBuilder xml = new StringBuilder();

        xml.append("""
                <fo:block
                    border="1pt solid #15803D"
                    color="#15803D"
                    padding="5pt"
                    text-align="center"
                    font-family="NotoSansKhmer"
                    font-weight="bold"
                    font-size="11pt"
                    space-before="6pt"
                    space-after="8pt">
                """);

        xml.append(escapeFo(labels.completed()));
        xml.append(" - ");
        xml.append(escapeFo(receipt.getGrnNumber()));

        xml.append("</fo:block>");

        return xml.toString();
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private void append(
            StringBuilder builder,
            String content
    ) {

        if (content != null && !content.isBlank()) {
            builder.append(content).append('\n');
        }
    }

    private void validatePdfOutput(byte[] pdfBytes) {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new PdfGenerationException(
                    "PDF renderer returned an empty document"
            );
        }

        // Validate the PDF file signature.
        if (pdfBytes.length < 5
                || pdfBytes[0] != '%'
                || pdfBytes[1] != 'P'
                || pdfBytes[2] != 'D'
                || pdfBytes[3] != 'F'
                || pdfBytes[4] != '-') {

            throw new PdfGenerationException(
                    "Generated output is not a valid PDF file"
            );
        }
    }

    /**
     * Escapes dynamic text before inserting it into XML.
     */
    private String escapeFo(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
