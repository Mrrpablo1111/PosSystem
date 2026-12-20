package com.sh.sh.pos.system.notification.email.template;

import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceiptItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoodsReceiptEmailTemplate {
    public String buildGoodsReceiptCompletedEmail(GoodsReceipt grn) {

        String supplierName = escapeHtml(
                grn.getSupplier().getName()
        );

        String grnNumber = escapeHtml(grn.getGrnNumber());

        String poNumber = escapeHtml(
                grn.getPurchaseOrder().getPoNumber()
        );

        String receivedDate = grn.getReceivedDate() != null
                ? grn.getReceivedDate().toString()
                : "-";

        StringBuilder rows = new StringBuilder();

        List<GoodsReceiptItem> items = grn.getItems();

        for (GoodsReceiptItem item : items) {

            String productName = item.getProduct() != null
                    ? escapeHtml(item.getProduct().getName())
                    : "Unknown product";

            rows.append("""
                    <tr>
                        <td style="padding:12px;border-bottom:1px solid #e5e7eb;">
                            %s
                        </td>
                        <td style="padding:12px;text-align:center;border-bottom:1px solid #e5e7eb;">
                            %d
                        </td>
                        <td style="padding:12px;text-align:center;border-bottom:1px solid #e5e7eb;color:#047857;font-weight:600;">
                            %d
                        </td>
                        <td style="padding:12px;text-align:center;border-bottom:1px solid #e5e7eb;color:#b45309;">
                            %d
                        </td>
                        <td style="padding:12px;text-align:center;border-bottom:1px solid #e5e7eb;color:#b91c1c;">
                            %d
                        </td>
                    </tr>
                    """.formatted(
                    productName,
                    safeQuantity(item.getReceivedQuantity()),
                    safeQuantity(item.getAcceptedQuantity()),
                    safeQuantity(item.getDamagedQuantity()),
                    safeQuantity(item.getRejectedQuantity())
            ));
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Goods Receipt Confirmation</title>
                </head>
                <body style="
                    margin:0;
                    padding:24px;
                    background:#f4f5f7;
                    font-family:Arial,Helvetica,sans-serif;
                    color:#111827;
                ">
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           role="presentation">
                        <tr>
                            <td align="center">
                                <table width="650" cellpadding="0" cellspacing="0"
                                       role="presentation"
                                       style="background:#ffffff;border-radius:12px;
                                              border:1px solid #e5e7eb;">

                                    <tr>
                                        <td style="background:#0f766e;padding:28px;
                                                   color:#ffffff;border-radius:12px 12px 0 0;">
                                            <h2 style="margin:0;">SH POS System</h2>
                                            <p style="margin:8px 0 0;color:#d1fae5;">
                                                Goods Receipt Confirmation
                                            </p>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:28px;">
                                            <h3 style="margin-top:0;">
                                                Hello %s,
                                            </h3>

                                            <p style="line-height:1.7;color:#4b5563;">
                                                This email confirms that the goods
                                                associated with your purchase order
                                                have been received and inspected.
                                            </p>

                                            <table width="100%%" cellpadding="8"
                                                   cellspacing="0"
                                                   style="background:#f9fafb;border-radius:8px;">
                                                <tr>
                                                    <td><b>Goods Receipt:</b></td>
                                                    <td>%s</td>
                                                </tr>
                                                <tr>
                                                    <td><b>Purchase Order:</b></td>
                                                    <td>%s</td>
                                                </tr>
                                                <tr>
                                                    <td><b>Received Date:</b></td>
                                                    <td>%s</td>
                                                </tr>
                                            </table>

                                            <h3 style="margin-top:28px;">
                                                Received Items
                                            </h3>

                                            <table width="100%%" cellpadding="0"
                                                   cellspacing="0"
                                                   style="border-collapse:collapse;
                                                          font-size:13px;">
                                                <thead>
                                                    <tr style="background:#f3f4f6;">
                                                        <th align="left" style="padding:12px;">Product</th>
                                                        <th style="padding:12px;">Received</th>
                                                        <th style="padding:12px;">Accepted</th>
                                                        <th style="padding:12px;">Damaged</th>
                                                        <th style="padding:12px;">Rejected</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    %s
                                                </tbody>
                                            </table>

                                            <p style="margin-top:24px;color:#4b5563;
                                                      line-height:1.7;">
                                                Thank you for your cooperation.
                                                Please contact our store if you have
                                                any questions regarding this receipt.
                                            </p>

                                            <p style="margin-top:28px;">
                                                Best regards,<br>
                                                <b>SH POS System</b>
                                            </p>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:16px;text-align:center;
                                                   border-top:1px solid #e5e7eb;
                                                   color:#9ca3af;font-size:11px;">
                                            © 2026 SH POS System · Secure · Fast · Reliable
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(
                supplierName,
                grnNumber,
                poNumber,
                escapeHtml(receivedDate),
                rows
        );
    }

    private int safeQuantity(Integer quantity) {
        return quantity == null ? 0 : quantity;
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
