
package com.sh.sh.pos.system.goodreceipt.service.pdf;

import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLabels;
import com.sh.sh.pos.system.supplier.model.Supplier;

import org.springframework.stereotype.Component;

@Component
public class GoodsReceiptPdfFoBuilder {

    private static final String FONT = "NotoSansKhmer";
    private static final String EMPTY = "-";

    private static final String BLACK = "#000000";
    private static final String DARK_GRAY = "#3C3C3C";
    private static final String GREEN = "#15803D";

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    /**
     * Document title, brand and GRN number.
     */
    public String buildTitle(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        return """
                <fo:block
                    font-family="%s"
                    font-weight="bold"
                    font-size="17pt"
                    color="%s"
                    text-align="center"
                    space-after="2pt">
                    %s
                </fo:block>

                <fo:block
                    font-family="%s"
                    font-size="11pt"
                    color="%s"
                    text-align="center"
                    space-after="5pt">
                    %s
                </fo:block>

                <fo:block
                    font-family="%s"
                    font-size="9pt"
                    text-align="center"
                    space-after="5pt">
                    %s : %s
                </fo:block>
                """.formatted(
                FONT,
                BLACK,
                escape(labels.title()),

                FONT,
                DARK_GRAY,
                escape(getBrand(receipt)),

                FONT,
                escape(labels.grnNumber()),
                escape(value(receipt.getGrnNumber()))
        );
    }

    /**
     * Status badge and received date.
     */
    public String buildStatusBadge(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        boolean completed =
                receipt.getStatus() == GoodsReceiptStatus.COMPLETED;

        String statusBlock;

        if (completed) {

            statusBlock = """
                    <fo:block
                        font-family="%s"
                        font-weight="bold"
                        font-size="10pt"
                        color="%s"
                        text-align="center"
                        space-after="2pt">
                        %s
                    </fo:block>
                    """.formatted(
                    FONT,
                    GREEN,
                    escape(labels.completed())
            );

        } else {

            String status = receipt.getStatus() != null
                    ? receipt.getStatus().name()
                    : EMPTY;

            statusBlock = """
                    <fo:block
                        font-family="%s"
                        font-weight="bold"
                        font-size="9pt"
                        color="%s"
                        text-align="center"
                        space-after="2pt">
                        %s : %s
                    </fo:block>
                    """.formatted(
                    FONT,
                    DARK_GRAY,
                    escape(labels.status()),
                    escape(status)
            );
        }

        String receivedDate = receipt.getReceivedDate() != null
                ? receipt.getReceivedDate().format(DATE_FMT)
                : EMPTY;

        return statusBlock + """
                <fo:block
                    font-family="%s"
                    font-size="8pt"
                    color="%s"
                    text-align="center"
                    space-after="8pt">
                    %s : %s
                </fo:block>
                """.formatted(
                FONT,
                DARK_GRAY,
                escape(labels.receivedDate()),
                escape(receivedDate)
        );
    }

    /**
     * Supplier information and GRN metadata.
     */
    public String buildSupplierAndMeta(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        Supplier supplier = receipt.getSupplier();

        StringBuilder left = new StringBuilder();

        left.append(infoLine(
                labels.supplier(),
                supplier != null
                        ? value(supplier.getName())
                        : EMPTY,
                false
        ));

        left.append(infoLine(
                labels.contactPerson(),
                supplier != null
                        ? value(supplier.getContactPerson())
                        : EMPTY,
                false
        ));

        left.append(infoLine(
                labels.address(),
                supplier != null
                        ? value(supplier.getAddress())
                        : EMPTY,
                false
        ));

        left.append(infoLine(
                labels.tin(),
                supplier != null
                        ? value(supplier.getTaxNumber())
                        : EMPTY,
                false
        ));

        left.append(infoLine(
                labels.phone(),
                supplier != null
                        ? value(supplier.getPhone())
                        : EMPTY,
                false
        ));

        String receivedBy = receipt.getReceivedBy() != null
                ? "ID: " + receipt.getReceivedBy().getId()
                : EMPTY;

        String status = receipt.getStatus() != null
                ? receipt.getStatus().name()
                : EMPTY;

        String purchaseOrder = receipt.getPurchaseOrder() != null
                ? value(receipt.getPurchaseOrder().getPoNumber())
                : EMPTY;

        StringBuilder right = new StringBuilder();

        right.append(infoLine(
                labels.grnNumber(),
                value(receipt.getGrnNumber()),
                true
        ));

        right.append(infoLine(
                labels.purchaseOrder(),
                purchaseOrder,
                true
        ));

        right.append(infoLine(
                labels.status(),
                status,
                true
        ));

        right.append(infoLine(
                labels.receivedBy(),
                receivedBy,
                true
        ));

        right.append(infoLine(
                labels.grnId(),
                receipt.getId() != null
                        ? String.valueOf(receipt.getId())
                        : EMPTY,
                true
        ));

        return twoColumnTable(
                left.toString(),
                right.toString(),
                "8pt"
        );
    }

    /**
     * Branch, warehouse, received date and purchase order.
     */
    public String buildDeliveryInfo(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        String branch = receipt.getBranch() != null
                ? value(receipt.getBranch().getName())
                : EMPTY;

        String warehouse = receipt.getWarehouse() != null
                ? value(receipt.getWarehouse().getName())
                : EMPTY;

        String receivedDate = receipt.getReceivedDate() != null
                ? receipt.getReceivedDate().format(DATE_FMT)
                : EMPTY;

        String purchaseOrder = receipt.getPurchaseOrder() != null
                ? value(receipt.getPurchaseOrder().getPoNumber())
                : EMPTY;

        String left = infoLine(
                labels.branch(),
                branch,
                false
        ) + infoLine(
                labels.warehouse(),
                warehouse,
                false
        );

        String right = infoLine(
                labels.receivedDate(),
                receivedDate,
                true
        ) + infoLine(
                labels.purchaseOrder(),
                purchaseOrder,
                true
        );

        return twoColumnTable(left, right, "10pt");
    }

    /**
     * Optional receipt notes.
     */
    public String buildNotes(
            GoodsReceipt receipt,
            PdfLabels labels
    ) {

        if (receipt.getNote() == null
                || receipt.getNote().isBlank()) {
            return "";
        }

        return """
                <fo:block
                    font-family="%s"
                    font-weight="bold"
                    font-size="9pt"
                    color="%s"
                    space-before="5pt"
                    space-after="2pt">
                    %s :
                </fo:block>

                <fo:block
                    font-family="%s"
                    font-size="8pt"
                    color="%s"
                    space-after="10pt">
                    %s
                </fo:block>
                """.formatted(
                FONT,
                BLACK,
                escape(labels.note()),

                FONT,
                DARK_GRAY,
                escape(receipt.getNote())
        );
    }

    /**
     * Three signature columns.
     */


    public String buildSignatureRow(PdfLabels labels) {

        Objects.requireNonNull(labels, "PDF labels are required");

        StringBuilder xml = new StringBuilder();

        xml.append("""
        <fo:block
            space-before="24pt"
            space-after="8pt">

            <fo:table
                table-layout="fixed"
                width="100%">

                <fo:table-column column-width="33.33%"/>
                <fo:table-column column-width="33.33%"/>
                <fo:table-column column-width="33.34%"/>

                <fo:table-body>
                    <fo:table-row>
        """);

        appendSignatureCell(xml, labels.preparedBy());
        appendSignatureCell(xml, labels.checkedBy());
        appendSignatureCell(xml, labels.signatureReceivedBy());

        xml.append("""
                    </fo:table-row>
                </fo:table-body>

            </fo:table>
        </fo:block>
        """);

        return xml.toString();
    }

    private void appendSignatureCell(
            StringBuilder xml,
            String label
    ) {

        xml.append("""
        <fo:table-cell
            padding="5pt"
            display-align="after">

            <fo:block
                font-family="NotoSansKhmer"
                font-size="8pt"
                text-align="center">
        """);

        xml.append(escape(label));

        xml.append("""
            </fo:block>

            <fo:block
                border-bottom="0.7pt solid #333333"
                height="25pt"
                space-after="5pt"/>

        </fo:table-cell>
        """);
    }


    /**
     * Brand from the receipt's store.
     */
    public String getBrand(GoodsReceipt receipt) {

        return Optional.ofNullable(receipt.getBranch())
                .map(branch -> branch.getStore())
                .map(store -> store.getBrand())
                .filter(brand -> !brand.isBlank())
                .orElse("SH-POS");
    }


    private String twoColumnTable(
            String left,
            String right,
            String marginBottom
    ) {

        return """
            <fo:block space-after="%s">

                <fo:table
                    table-layout="fixed"
                    width="100%%"
                    border-collapse="collapse">

                    <fo:table-column column-width="50%%"/>
                    <fo:table-column column-width="50%%"/>

                    <fo:table-body>
                        <fo:table-row>

                            <fo:table-cell
                                padding-right="10pt">
                                %s
                            </fo:table-cell>

                            <fo:table-cell>
                                %s
                            </fo:table-cell>

                        </fo:table-row>
                    </fo:table-body>

                </fo:table>

            </fo:block>
            """.formatted(
                escape(marginBottom),
                left,
                right
        );
    }


    private String infoLine(
            String label,
            String value,
            boolean right
    ) {

        return """
                <fo:block
                    font-family="%s"
                    font-size="8pt"
                    line-height="1.4"
                    color="%s"
                    text-align="%s"
                    space-after="3pt">

                    <fo:inline
                        font-weight="bold"
                        color="%s">
                        %s :
                    </fo:inline>

                    <fo:inline>
                        %s
                    </fo:inline>

                </fo:block>
                """.formatted(
                FONT,
                DARK_GRAY,
                right ? "right" : "left",
                BLACK,
                escape(label),
                escape(value != null ? value : EMPTY)
        );
    }

    private String signatureCell(String label) {

        return """
                <fo:table-cell
                    padding="8pt"
                    display-align="after">

                    <fo:block
                        font-family="%s"
                        font-size="8pt"
                        space-before="30pt"
                        border-bottom="0.6pt solid %s"
                        space-after="5pt">
                        &#160;
                    </fo:block>

                    <fo:block
                        font-family="%s"
                        font-weight="bold"
                        font-size="8pt"
                        color="%s"
                        text-align="center">
                        %s
                    </fo:block>

                </fo:table-cell>
                """.formatted(
                FONT,
                DARK_GRAY,
                FONT,
                BLACK,
                escape(label)
        );
    }

    private String value(String text) {

        return text != null && !text.isBlank()
                ? text
                : EMPTY;
    }

    private String escape(String text) {

        if (text == null) {
            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

}
