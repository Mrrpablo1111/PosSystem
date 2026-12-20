package com.sh.sh.pos.system.goodreceipt.service.pdf;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.sh.sh.pos.system.enums.GoodsReceiptStatus;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLabels;
import com.sh.sh.pos.system.supplier.model.Supplier;
import org.springframework.stereotype.Component;

@Component
public class GoodsReceiptPdfLayout {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private static final String EMPTY = "-";

    public void addTitle(
            Document doc,
            GoodsReceipt receipt,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        doc.add(new Paragraph(labels.title())
                .setFont(bold)
                .setFontSize(17)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(black())
                .setMarginBottom(2));

        doc.add(new Paragraph(getBrand(receipt))
                .setFont(normal)
                .setFontSize(11)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(darkGray())
                .setMarginBottom(5));

        doc.add(new Paragraph(
                labels.grnNumber() + " : " + value(receipt.getGrnNumber())
        )
                .setFont(normal)
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(5));
    }

    public void addStatusBadge(
            Document doc,
            GoodsReceipt receipt,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        boolean completed =
                receipt.getStatus() == GoodsReceiptStatus.COMPLETED;

        if (completed) {
            doc.add(new Paragraph(labels.completed())
                    .setFont(bold)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(stampGreen())
                    .setMarginBottom(2));
        } else {
            String status = receipt.getStatus() != null
                    ? receipt.getStatus().name()
                    : EMPTY;

            doc.add(new Paragraph(labels.status() + " : " + status)
                    .setFont(bold)
                    .setFontSize(9)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(darkGray())
                    .setMarginBottom(2));
        }

        String date = receipt.getReceivedDate() != null
                ? receipt.getReceivedDate().format(DATE_FMT)
                : EMPTY;

        doc.add(new Paragraph(labels.receivedDate() + " : " + date)
                .setFont(normal)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(darkGray())
                .setMarginBottom(8));
    }


    public void addSupplierAndMeta(
            Document doc,
            GoodsReceipt receipt,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        Supplier supplier = receipt.getSupplier();

        Table table = new Table(
                UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(8);

        Cell left = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingRight(10);

        left.add(labelValue(
                labels.supplier(),
                supplier != null ? value(supplier.getName()) : EMPTY,
                bold, normal));

        left.add(labelValue(
                labels.contactPerson(),
                supplier != null ? value(supplier.getContactPerson()) : EMPTY,
                bold, normal));

        left.add(labelValue(
                labels.address(),
                supplier != null ? value(supplier.getAddress()) : EMPTY,
                bold, normal));

        left.add(labelValue(
                labels.tin(),
                supplier != null ? value(supplier.getTaxNumber()) : EMPTY,
                bold, normal));

        left.add(labelValue(
                labels.phone(),
                supplier != null ? value(supplier.getPhone()) : EMPTY,
                bold, normal));

        table.addCell(left);

        Cell right = new Cell()
                .setBorder(Border.NO_BORDER);

        right.add(labelValueRight(
                labels.grnNumber(),
                value(receipt.getGrnNumber()),
                bold, normal));

        right.add(labelValueRight(
                labels.purchaseOrder(),
                receipt.getPurchaseOrder() != null
                        ? value(receipt.getPurchaseOrder().getPoNumber())
                        : EMPTY,
                bold, normal));

        right.add(labelValueRight(
                labels.status(),
                receipt.getStatus() != null
                        ? receipt.getStatus().name()
                        : EMPTY,
                bold, normal));

        right.add(labelValueRight(
                labels.receivedBy(),
                receipt.getReceivedBy() != null
                        ? "ID: " + receipt.getReceivedBy().getId()
                        : EMPTY,
                bold,
                normal
        ));

        right.add(labelValueRight(
                labels.grnId(),
                receipt.getId() != null
                        ? String.valueOf(receipt.getId())
                        : EMPTY,
                bold, normal));

        table.addCell(right);

        doc.add(table);
    }


    public void addDeliveryInfo(
            Document doc,
            GoodsReceipt receipt,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        Table table = new Table(
                UnitValue.createPercentArray(new float[]{1, 1})
        )
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(10);

        // LEFT COLUMN
        Cell left = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingRight(10);

        left.add(labelValue(
                labels.branch(),
                receipt.getBranch() != null
                        ? value(receipt.getBranch().getName())
                        : EMPTY,
                bold,
                normal
        ));

        left.add(labelValue(
                labels.warehouse(),
                receipt.getWarehouse() != null
                        ? value(receipt.getWarehouse().getName())
                        : EMPTY,
                bold,
                normal
        ));

        table.addCell(left);

        // RIGHT COLUMN
        Cell right = new Cell()
                .setBorder(Border.NO_BORDER);

        right.add(labelValueRight(
                labels.receivedDate(),
                receipt.getReceivedDate() != null
                        ? receipt.getReceivedDate().format(DATE_FMT)
                        : EMPTY,
                bold,
                normal
        ));

        right.add(labelValueRight(
                labels.purchaseOrder(),
                receipt.getPurchaseOrder() != null
                        ? value(receipt.getPurchaseOrder().getPoNumber())
                        : EMPTY,
                bold,
                normal
        ));

        table.addCell(right);

        doc.add(table);
    }

    public void addNotes(
            Document doc,
            GoodsReceipt receipt,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        if (receipt.getNote() == null || receipt.getNote().isBlank()) {
            return;
        }

        doc.add(new Paragraph(labels.note() + " :")
                .setFont(bold)
                .setFontSize(9)
                .setFontColor(black())
                .setMarginBottom(2));

        doc.add(new Paragraph(receipt.getNote())
                .setFont(normal)
                .setFontSize(8)
                .setFontColor(darkGray())
                .setMarginBottom(10));
    }

    public void addSignatureRow(
            Document doc,
            PdfFont bold,
            PdfFont normal,
            PdfLabels labels
    ) {
        doc.add(new Paragraph(" ").setMarginBottom(8));

        Table table = new Table(
                UnitValue.createPercentArray(new float[]{1, 1, 1}))
                .setWidth(UnitValue.createPercentValue(100));

        table.addCell(signatureCell(
                labels.preparedBy(),
                bold,
                normal
        ));

        table.addCell(signatureCell(
                labels.checkedBy(),
                bold,
                normal
        ));

        table.addCell(signatureCell(
                labels.signatureReceivedBy(),
                bold,
                normal
        ));

        doc.add(table);
    }

    public String getBrand(GoodsReceipt receipt) {
        return Optional.ofNullable(receipt.getBranch())
                .map(branch -> branch.getStore())
                .map(store -> store.getBrand())
                .filter(value -> value != null && !value.isBlank())
                .orElse("SH-POS");
    }

    private Paragraph labelValue(
            String label,
            String value,
            PdfFont bold,
            PdfFont normal
    ) {
        return new Paragraph()
                .setMarginBottom(3)
                .add(new Text(label + " : ")
                        .setFont(bold)
                        .setFontSize(7.5f)
                        .setFontColor(black()))
                .add(new Text(value == null ? EMPTY : value)
                        .setFont(normal)
                        .setFontSize(8)
                        .setFontColor(darkGray()));
    }

    private Paragraph labelValueRight(
            String label,
            String value,
            PdfFont bold,
            PdfFont normal
    ) {
        return new Paragraph()
                .setMarginBottom(3)
                .setTextAlignment(TextAlignment.RIGHT)
                .add(new Text(label + " : ")
                        .setFont(bold)
                        .setFontSize(7.5f)
                        .setFontColor(black()))
                .add(new Text(value != null ? value : EMPTY)
                        .setFont(normal)
                        .setFontSize(8)
                        .setFontColor(darkGray()));
    }

    private Cell signatureCell(
            String label,
            PdfFont bold,
            PdfFont normal
    ) {
        Cell cell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPadding(8);

        cell.add(new Paragraph("\n\n\n")
                .setFont(normal)
                .setFontSize(8));

        cell.add(new Paragraph(
                "________________________________")
                .setFont(normal)
                .setFontSize(8)
                .setFontColor(darkGray()));

        cell.add(new Paragraph(label)
                .setFont(bold)
                .setFontSize(8)
                .setFontColor(black()));

        return cell;
    }

    private String value(String text) {
        return text != null && !text.isBlank() ? text : EMPTY;
    }

    private Color black() {
        return new DeviceRgb(0, 0, 0);
    }

    private Color darkGray() {
        return new DeviceRgb(60, 60, 60);
    }

    private DeviceRgb stampGreen() {
        return new DeviceRgb(21, 128, 61);
    }
}
