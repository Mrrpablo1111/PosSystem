package com.sh.sh.pos.system.supplier.mapper;


import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerInvoiceDTO;

public class SupplierLedgerMapper {
    private SupplierLedgerMapper() {}
    public static SupplierLedgerInvoiceDTO toInvoiceDTO(
            PurchaseInvoice invoice) {

        return SupplierLedgerInvoiceDTO.builder()
                .invoiceId(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .totalAmount(invoice.getTotalAmount())
                .paidAmount(invoice.getPaidAmount())
                .balanceAmount(invoice.getBalanceAmount())
                .paymentStatus(invoice.getPaymentStatus().name())
                .build();
    }
}