package com.sh.sh.pos.system.purchase.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.sh.sh.pos.system.domain.PurchaseOrderStatus;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.stereotype.Component;

import com.sh.sh.pos.system.currency.mapper.CurrencyMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.currency.model.Currency;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.purchase.model.PurchaseOrder;
import com.sh.sh.pos.system.purchase.model.PurchaseOrderItem;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.purchase.dto.PurchaseInvoiceSummaryDTO;
import com.sh.sh.pos.system.purchase.dto.PurchaseOrderDTO;
import com.sh.sh.pos.system.purchase.dto.PurchaseOrderItemDTO;
import com.sh.sh.pos.system.purchase.dto.CreatePurchaseOrderRequest;
import com.sh.sh.pos.system.purchase.dto.CreatePurchaseOrderRequest.PurchaseOrderItemRequest;

import lombok.RequiredArgsConstructor;

@Mapper(
        componentModel = "spring",
        uses = CurrencyMapper.class
)
public interface PurchaseOrderMapper {

        // Entity -> Response DTO

        @Mapping(target = "supplierId", source = "supplier.id")
        @Mapping(target = "supplierName", source = "supplier.name")
        @Mapping(target = "branchId", source = "branch.id")
        @Mapping(target = "branchName", source = "branch.name")
        @Mapping(
                target = "status",
                expression = "java(order.getStatus() == null ? null : order.getStatus().name())"
        )
        @Mapping(
                target = "fullyReceived",
                expression = "java(isFullyReceived(order))"
        )
        @Mapping(
                target = "overdue",
                expression = "java(isOverdue(order))"
        )
        @Mapping(
                target = "items",
                expression = "java(mapItems(order.getItems()))"
        )
        @Mapping(
                target = "invoices",
                expression = "java(mapInvoices(order))"
        )
        PurchaseOrderDTO toDTO(PurchaseOrder order);


        // Item Entity -> Item DTO

        @Mapping(target = "productId", source = "product.id")
        @Mapping(target = "productName", source = "product.name")
        @Mapping(target = "variantId", source = "variant.id")
        @Mapping(target = "variantName", source = "variant.name")
        @Mapping(
                target = "fullyReceived",
                expression = "java(item.isFullyReceived())"
        )
        PurchaseOrderItemDTO toItemDTO(PurchaseOrderItem item);


        // Create Request -> PurchaseOrder Entity

        @Mapping(target = "id", ignore = true)
        @Mapping(target = "poNumber", ignore = true)
        @Mapping(target = "status", ignore = true)
        @Mapping(target = "receivedDate", ignore = true)
        @Mapping(target = "sentToSupplierAt", ignore = true)
        @Mapping(target = "receiptConfirmationSentAt", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
        @Mapping(target = "updatedAt", ignore = true)

        @Mapping(target = "supplier", source = "supplier")
        @Mapping(target = "branch", source = "branch")
        @Mapping(target = "currency", source = "currency")

        @Mapping(target = "paymentTermDays", source = "request.paymentTermDays")
        @Mapping(target = "paymentDueDate", source = "paymentDueDate")
        @Mapping(target = "items", ignore = true)
        @Mapping(target = "purchaseInvoices", ignore = true)
        PurchaseOrder toEntity(
                CreatePurchaseOrderRequest request,
                Supplier supplier,
                Branch branch,
                Currency currency,
                List<PurchaseOrderItem> items,
                LocalDate paymentDueDate
        );


        @AfterMapping
        default void attachItems(
                @MappingTarget PurchaseOrder order,
                List<PurchaseOrderItem> items
        ) {
                if (items == null) {
                        order.setItems(List.of());
                        return;
                }

                items.forEach(item -> item.setPurchaseOrder(order));
                order.setItems(items);
        }


        // Create Item Request -> Item Entity

        @Mapping(target = "id", ignore = true)
        @Mapping(target = "purchaseOrder", ignore = true)
        @Mapping(target = "product", source = "product")
        @Mapping(target = "variant", source = "variant")
        @Mapping(target = "receivedQuantity", constant = "0")
        @Mapping(
                target = "remainingQuantity",
                source = "request.requestedQuantity"
        )
        @Mapping(
                target = "discountPct",
                expression = "java(orZero(request.getDiscountPct()))"
        )
        @Mapping(
                target = "totalCost",
                expression = "java(calculateLineTotal(request))"
        )
        PurchaseOrderItem toItemEntity(
                PurchaseOrderItemRequest request,
                Product product,
                ProductVariant variant
        );


        // Helpers

        default List<PurchaseOrderItemDTO> mapItems(
                List<PurchaseOrderItem> items
        ) {
                if (items == null) {
                        return List.of();
                }

                return items.stream()
                        .map(this::toItemDTO)
                        .toList();
        }


        default List<PurchaseInvoiceSummaryDTO> mapInvoices(
                PurchaseOrder order
        ) {
                if (order.getPurchaseInvoices() == null) {
                        return List.of();
                }

                return order.getPurchaseInvoices().stream()
                        .map(invoice -> PurchaseInvoiceSummaryDTO.builder()
                                .id(invoice.getId())
                                .invoiceNumber(invoice.getInvoiceNumber())
                                .status(
                                        invoice.getStatus() == null
                                                ? null
                                                : invoice.getStatus().name()
                                )
                                .build())
                        .toList();
        }


        default boolean isFullyReceived(PurchaseOrder order) {
                return order.getItems() != null
                        && !order.getItems().isEmpty()
                        && order.getItems().stream()
                        .allMatch(PurchaseOrderItem::isFullyReceived);
        }


        default boolean isOverdue(PurchaseOrder order) {

                if (order.getExpectedDelivery() == null ||
                        order.getExpectedDelivery().isAfter(LocalDate.now()) ||
                        order.getReceivedDate() != null ||
                        order.getStatus() == null) {
                        return false;
                }

                return order.getStatus() == PurchaseOrderStatus.PENDING
                        || order.getStatus() == PurchaseOrderStatus.APPROVED
                        || order.getStatus() == PurchaseOrderStatus.PARTIALLY_RECEIVED;
        }

        default BigDecimal orZero(BigDecimal value) {
                return value == null ? BigDecimal.ZERO : value;
        }


        default BigDecimal calculateLineTotal(
                PurchaseOrderItemRequest request
        ) {
                BigDecimal quantity = BigDecimal.valueOf(
                        request.getRequestedQuantity()
                );

                BigDecimal base = request.getUnitCost().multiply(quantity);

                BigDecimal discount = orZero(request.getDiscountPct());

                return base.multiply(
                        BigDecimal.ONE.subtract(
                                discount.divide(BigDecimal.valueOf(100))
                        )
                );
        }
}