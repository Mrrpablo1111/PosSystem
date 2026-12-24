package com.sh.sh.pos.system.purchase.mapper;

import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceDTO;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceItemDTO;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoice;
import com.sh.sh.pos.system.purchase.model.PurchaseInvoiceItem;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PurchaseInvoiceMapper {

        @Mapping(target = "id", ignore = true)
        @Mapping(target = "invoiceNumber", ignore = true)
        @Mapping(target = "purchaseOrder", ignore = true)
        @Mapping(target = "store", ignore = true)
        @Mapping(target = "supplier", ignore = true)
        @Mapping(target = "branch", ignore = true)
        @Mapping(target = "status", ignore = true)
        @Mapping(target = "subtotal", ignore = true)
        @Mapping(target = "totalAmount", ignore = true)
        @Mapping(target = "paidAmount", ignore = true)
        @Mapping(target = "balanceAmount", ignore = true)
        @Mapping(target = "paymentStatus", ignore = true)
        @Mapping(target = "items", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
        @Mapping(target = "updatedAt", ignore = true)
        PurchaseInvoice toEntity(PurchaseInvoiceDTO dto);

        @Mapping(target = "storeId", source = "store.id")
        @Mapping(target = "supplierId", source = "supplier.id")
        @Mapping(target = "branchId", source = "branch.id")
        @Mapping(target = "purchaseOrderId", source = "purchaseOrder.id")
        @Mapping(target = "purchaseOrderNumber", source = "purchaseOrder.poNumber")
        PurchaseInvoiceDTO toDTO(PurchaseInvoice invoice);

        @Mapping(target = "productId", source = "product.id")
        @Mapping(target = "variantId", source = "variant.id")
        PurchaseInvoiceItemDTO toItemDTO(PurchaseInvoiceItem item);
}