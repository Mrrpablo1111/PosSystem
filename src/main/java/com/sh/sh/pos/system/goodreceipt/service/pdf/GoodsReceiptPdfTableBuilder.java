
package com.sh.sh.pos.system.goodreceipt.service.pdf;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceiptItem;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLabels;

import org.springframework.stereotype.Component;

@Component
public class GoodsReceiptPdfTableBuilder {

    private static final String FONT = "NotoSansKhmer";
    private static final String EMPTY = "-";

    // Document colors
    private static final String NAVY = "#17365D";
    private static final String BLACK = "#202B3C";
    private static final String DARK_GRAY = "#526174";
    private static final String LIGHT_GRAY = "#D9E1EA";
    private static final String ROW_ALT = "#F3F6FA";
    private static final String WHITE = "#FFFFFF";
    private static final String GREEN = "#15803D";
    private static final String TOTAL_BG = "#EAF0F7";
    private static final String GRAND_BG = "#17365D";

    // 11 columns = exactly 100%
    private static final String[] COLUMN_WIDTHS = {
            "4%",
            "8%",
            "16%",
            "9%",
            "9%",
            "7%",
            "7%",
            "7%",
            "7%",
            "12%",
            "14%"
    };

    // =========================================================
    // ITEM TABLE
    // =========================================================

    public String buildItemsTable(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {
        validateInputs(receipt, labels);

        StringBuilder fo = new StringBuilder();

        String[] headers = {
                "#",
                labels.sku(),
                labels.product(),
                labels.variant(),
                labels.batch(),
                labels.received(),
                labels.accepted(),
                labels.damaged(),
                labels.rejected(),
                labels.unitCost(),
                labels.acceptedValue()
        };

        fo.append("""
                <fo:block space-after="6pt">
                    <fo:table
                        table-layout="fixed"
                        width="100%"
                        border-collapse="collapse">
                """);

        // Define column widths
        for (String width : COLUMN_WIDTHS) {
            fo.append("""
                    <fo:table-column column-width="%s"/>
                    """.formatted(width));
        }

        // Header
        fo.append("<fo:table-header>");
        fo.append("<fo:table-row>");

        for (String header : headers) {
            fo.append(headerCell(header));
        }

        fo.append("</fo:table-row>");
        fo.append("</fo:table-header>");

        // Body
        fo.append("<fo:table-body>");

        List<GoodsReceiptItem> items = receipt.getItems();

        if (items == null || items.isEmpty()) {
            fo.append(buildEmptyRow(labels.noItems()));
        } else {
            int rowNumber = 1;

            for (GoodsReceiptItem item : items) {
                if (item == null) {
                    throw new IllegalArgumentException(
                            "Goods receipt contains a null item"
                    );
                }

                fo.append(buildItemRow(item, rowNumber++));
            }
        }

        fo.append("""
                    </fo:table-body>
                </fo:table>
            </fo:block>
            """);

        return fo.toString();
    }

    private String buildEmptyRow(String message) {
        return """
                <fo:table-row>
                    <fo:table-cell
                        number-columns-spanned="11"
                        padding="12pt"
                        background-color="%s"
                        border="0.5pt solid %s">

                        <fo:block
                            font-family="%s"
                            font-size="9pt"
                            color="%s"
                            text-align="center">
                            %s
                        </fo:block>

                    </fo:table-cell>
                </fo:table-row>
                """.formatted(
                ROW_ALT,
                LIGHT_GRAY,
                FONT,
                DARK_GRAY,
                escape(message)
        );
    }

    // =========================================================
    // ITEM ROW
    // =========================================================

    private String buildItemRow(
            GoodsReceiptItem item,
            int rowNumber
    ) {
        boolean alternate = rowNumber % 2 == 0;

        String background = alternate ? ROW_ALT : WHITE;

        String sku = item.getProduct() != null
                ? value(item.getProduct().getSku())
                : EMPTY;

        String product = item.getProduct() != null
                ? value(item.getProduct().getName())
                : EMPTY;

        String variant = item.getProductVariant() != null
                ? value(item.getProductVariant().getName())
                : EMPTY;

        int received = nz(item.getReceivedQuantity());
        int accepted = nz(item.getAcceptedQuantity());
        int damaged = nz(item.getDamagedQuantity());
        int rejected = nz(item.getRejectedQuantity());

        BigDecimal unitCost = decimal(item.getUnitCost());

        BigDecimal acceptedValue = unitCost.multiply(
                BigDecimal.valueOf(accepted)
        );

        StringBuilder row = new StringBuilder();

        row.append("<fo:table-row>");

        row.append(dataCell(
                String.valueOf(rowNumber),
                background,
                false,
                "center"
        ));

        row.append(dataCell(
                sku, background, false, "left"
        ));

        row.append(dataCell(
                product, background, false, "left"
        ));

        row.append(dataCell(
                variant, background, false, "left"
        ));

        row.append(dataCell(
                value(item.getBatchNumber()),
                background,
                false,
                "center"
        ));

        row.append(dataCell(
                String.valueOf(received),
                background,
                false,
                "center"
        ));

        row.append(dataCell(
                String.valueOf(accepted),
                background,
                true,
                "center",
                GREEN
        ));

        row.append(dataCell(
                String.valueOf(damaged),
                background,
                false,
                "center"
        ));

        row.append(dataCell(
                String.valueOf(rejected),
                background,
                false,
                "center"
        ));

        row.append(dataCell(
                format(unitCost),
                background,
                false,
                "right"
        ));

        row.append(dataCell(
                format(acceptedValue),
                background,
                true,
                "right",
                GREEN
        ));

        row.append("</fo:table-row>");

        return row.toString();
    }

    // =========================================================
    // TOTALS TABLE
    // =========================================================

    public String buildTotals(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {
        validateInputs(receipt, labels);

        int received = 0;
        int accepted = 0;
        int damaged = 0;
        int rejected = 0;

        BigDecimal acceptedValue = BigDecimal.ZERO;

        List<GoodsReceiptItem> items = receipt.getItems();

        if (items != null) {
            for (GoodsReceiptItem item : items) {

                if (item == null) {
                    throw new IllegalArgumentException(
                            "Goods receipt contains a null item"
                    );
                }

                int itemReceived = nz(item.getReceivedQuantity());
                int itemAccepted = nz(item.getAcceptedQuantity());

                received += itemReceived;
                accepted += itemAccepted;
                damaged += nz(item.getDamagedQuantity());
                rejected += nz(item.getRejectedQuantity());

                acceptedValue = acceptedValue.add(
                        decimal(item.getUnitCost())
                                .multiply(
                                        BigDecimal.valueOf(itemAccepted)
                                )
                );
            }
        }

        String currency = currencySymbol(receipt);

        StringBuilder fo = new StringBuilder();

        /*
         * Outer table:
         *   Column 1 = empty space
         *   Column 2 = inner totals table
         */
        fo.append("""
                <fo:block
                    space-before="10pt"
                    space-after="14pt">

                    <fo:table
                        table-layout="fixed"
                        width="100%"
                        border-collapse="collapse">

                        <fo:table-column column-width="58%"/>
                        <fo:table-column column-width="42%"/>

                        <fo:table-body>
                            <fo:table-row>

                                <!-- First outer cell -->
                                <fo:table-cell>
                                    <fo:block/>
                                </fo:table-cell>

                                <!-- Second outer cell -->
                                <fo:table-cell>

                                    <!-- Inner totals table -->
                                    <fo:table
                                        table-layout="fixed"
                                        width="100%"
                                        border-collapse="collapse">

                                        <fo:table-column column-width="65%"/>
                                        <fo:table-column column-width="35%"/>

                                        <fo:table-body>
                """);

        fo.append(totalRow(
                labels.totalReceived(),
                String.valueOf(received)
        ));

        fo.append(totalRow(
                labels.totalAccepted(),
                String.valueOf(accepted)
        ));

        fo.append(totalRow(
                labels.totalDamaged(),
                String.valueOf(damaged)
        ));

        fo.append(totalRow(
                labels.totalRejected(),
                String.valueOf(rejected)
        ));

        fo.append(grandTotalRow(
                labels.totalAcceptedValue(),
                currency + " " + format(acceptedValue)
        ));

        /*
         * IMPORTANT:
         * Close tags in the correct nesting order.
         */
        fo.append("""
                                        </fo:table-body>
                                    </fo:table>
                                    <!-- Close second outer cell -->
                                </fo:table-cell>

                            </fo:table-row>
                        </fo:table-body>
                    </fo:table>

                </fo:block>
                """);

        return fo.toString();
    }

    // =========================================================
    // NORMAL TOTAL ROW
    // =========================================================

    private String totalRow(
            String label,
            String value
    ) {
        return """
                <fo:table-row>

                    <fo:table-cell
                        background-color="%s"
                        border="0.5pt solid %s"
                        padding="6pt">

                        <fo:block
                            font-family="%s"
                            font-size="8pt"
                            font-weight="bold"
                            color="%s">
                            %s
                        </fo:block>

                    </fo:table-cell>

                    <fo:table-cell
                        background-color="%s"
                        border="0.5pt solid %s"
                        padding="6pt">

                        <fo:block
                            font-family="%s"
                            font-size="8pt"
                            color="%s"
                            text-align="right">
                            %s
                        </fo:block>

                    </fo:table-cell>

                </fo:table-row>
                """.formatted(
                TOTAL_BG,
                LIGHT_GRAY,
                FONT,
                BLACK,
                escape(label),

                TOTAL_BG,
                LIGHT_GRAY,
                FONT,
                DARK_GRAY,
                escape(value)
        );
    }

    // =========================================================
    // GRAND TOTAL ROW
    // =========================================================

    private String grandTotalRow(
            String label,
            String value
    ) {
        return """
                <fo:table-row>

                    <fo:table-cell
                        background-color="%s"
                        border="0.7pt solid %s"
                        padding="8pt">

                        <fo:block
                            font-family="%s"
                            font-size="8pt"
                            font-weight="bold"
                            color="%s">
                            %s
                        </fo:block>

                    </fo:table-cell>

                    <fo:table-cell
                        background-color="%s"
                        border="0.7pt solid %s"
                        padding="8pt">

                        <fo:block
                            font-family="%s"
                            font-size="9pt"
                            font-weight="bold"
                            color="%s"
                            text-align="right">
                            %s
                        </fo:block>

                    </fo:table-cell>

                </fo:table-row>
                """.formatted(
                GRAND_BG,
                GRAND_BG,
                FONT,
                WHITE,
                escape(label),

                GRAND_BG,
                GRAND_BG,
                FONT,
                WHITE,
                escape(value)
        );
    }

    // =========================================================
    // HEADER CELL
    // =========================================================

    private String headerCell(String value) {
        return """
                <fo:table-cell
                    background-color="%s"
                    border="0.5pt solid %s"
                    padding="5pt"
                    display-align="center">

                    <fo:block
                        font-family="%s"
                        font-size="7pt"
                        font-weight="bold"
                        color="%s"
                        text-align="center"
                        line-height="1.3">
                        %s
                    </fo:block>

                </fo:table-cell>
                """.formatted(
                NAVY,
                WHITE,
                FONT,
                WHITE,
                escape(value)
        );
    }

    // =========================================================
    // DATA CELL
    // =========================================================

    private String dataCell(
            String value,
            String background,
            boolean bold,
            String alignment
    ) {
        return dataCell(
                value,
                background,
                bold,
                alignment,
                BLACK
        );
    }

    private String dataCell(
            String value,
            String background,
            boolean bold,
            String alignment,
            String textColor
    ) {
        String weight = bold ? "bold" : "normal";

        return """
                <fo:table-cell
                    background-color="%s"
                    border="0.5pt solid %s"
                    padding="5pt"
                    display-align="center">

                    <fo:block
                        font-family="%s"
                        font-weight="%s"
                        font-size="7.5pt"
                        color="%s"
                        text-align="%s"
                        line-height="1.3"
                        wrap-option="wrap">
                        %s
                    </fo:block>

                </fo:table-cell>
                """.formatted(
                background,
                LIGHT_GRAY,
                FONT,
                weight,
                textColor,
                alignment,
                escape(value)
        );
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private void validateInputs(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {
        if (receipt == null) {
            throw new IllegalArgumentException(
                    "Goods receipt is required"
            );
        }

        if (labels == null) {
            throw new IllegalArgumentException(
                    "PDF labels are required"
            );
        }
    }

    // =========================================================
    // CURRENCY
    // =========================================================

    private String currencySymbol(GoodsReceipt receipt) {

        if (receipt.getPurchaseOrder() != null
                && receipt.getPurchaseOrder().getCurrency() != null) {

            String symbol = receipt.getPurchaseOrder()
                    .getCurrency()
                    .getSymbol();

            if (symbol != null && !symbol.isBlank()) {
                return symbol.trim();
            }
        }

        return "$";
    }

    // =========================================================
    // VALUE HELPERS
    // =========================================================

    private int nz(Integer value) {
        return value != null ? value : 0;
    }

    private BigDecimal decimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String format(BigDecimal value) {
        return String.format(
                Locale.US,
                "%,.2f",
                decimal(value)
        );
    }

    private String value(String value) {
        return value != null && !value.isBlank()
                ? value.trim()
                : EMPTY;
    }

    // =========================================================
    // XML ESCAPING
    // =========================================================

    private String escape(String value) {
        if (value == null) {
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
