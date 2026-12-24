package com.sh.sh.pos.system.supplier.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerDTO;
import com.sh.sh.pos.system.supplier.dto.SupplierLedgerInvoiceDTO;
import com.sh.sh.pos.system.supplier.model.Supplier;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface SupplierLedgerMapper {

    @Mapping(target = "invoiceId", source = "id")
    SupplierLedgerInvoiceDTO toInvoiceDTO(PurchaseInvoice invoice);

    List<SupplierLedgerInvoiceDTO> toInvoiceDTOs(
            List<PurchaseInvoice> invoices
    );

    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "supplierName", source = "supplier.name")
    @Mapping(target = "totalPurchases", source = "totalPurchases")
    @Mapping(target = "totalPaid", source = "totalPaid")
    @Mapping(target = "outstandingBalance", source = "outstandingBalance")
    @Mapping(target = "invoices", source = "invoiceDTOs")
    SupplierLedgerDTO toLedgerDTO(
            Supplier supplier,
            BigDecimal totalPurchases,
            BigDecimal totalPaid,
            BigDecimal outstandingBalance,
            List<SupplierLedgerInvoiceDTO> invoiceDTOs
    );
}