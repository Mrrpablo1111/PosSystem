package com.sh.sh.pos.system.goodreceipt.mapper;

import java.util.List;

import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceiptItem;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptItemDTO;
import com.sh.sh.pos.system.goodreceipt.dto.GoodsReceiptResponseDTO;

/**
 * ADAPT: the source paths "supplier.name", "warehouse.name", "branch.name",
 * "receivedBy.fullName", "product.name", "productVariant.name" must match the
 * actual field names on your existing entities. Change them here only —
 * nothing else in the module depends on those names.
 */


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;


/**
 * Manual mapper (replaces the MapStruct interface). Same class name, package,
 * and method signatures — GoodsReceiptServiceImpl injects and uses it
 * unchanged. No annotation processing involved.
 */
@Mapper(componentModel = "spring")
public interface GoodsReceiptMapper {

    @Mapping(target = "status", expression =
            "java(e.getStatus() != null ? e.getStatus().name() : null)")
    @Mapping(target = "purchaseOrderId", source = "purchaseOrder.id")
    @Mapping(target = "poNumber", source = "purchaseOrder.poNumber")
    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "supplierName", source = "supplier.name")
    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "receivedById", source = "receivedBy.id")
    @Mapping(target = "receivedByName", source = "receivedBy.fullName")
    @Mapping(target = "totalReceivedQuantity",
            expression = "java(sumReceived(e))")
    @Mapping(target = "totalAcceptedQuantity",
            expression = "java(sumAccepted(e))")
    @Mapping(target = "totalDamagedQuantity",
            expression = "java(sumDamaged(e))")
    @Mapping(target = "totalRejectedQuantity",
            expression = "java(sumRejected(e))")
    GoodsReceiptDTO toDto(GoodsReceipt e);

    @Mapping(target = "status", expression =
            "java(e.getStatus() != null ? e.getStatus().name() : null)")
    @Mapping(target = "purchaseOrderId", source = "purchaseOrder.id")
    @Mapping(target = "poNumber", source = "purchaseOrder.poNumber")
    @Mapping(target = "supplierName", source = "supplier.name")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    @Mapping(target = "receivedByName", source = "receivedBy.fullName")
    @Mapping(target = "itemCount",
            expression = "java(e.getItems() != null ? e.getItems().size() : 0)")
    @Mapping(target = "totalReceivedQuantity",
            expression = "java(sumReceived(e))")
    @Mapping(target = "totalDamagedQuantity",
            expression = "java(sumDamaged(e))")
    GoodsReceiptResponseDTO toResponseDto(GoodsReceipt e);

    List<GoodsReceiptResponseDTO> toResponseDtoList(
            List<GoodsReceipt> entities
    );

    @Mapping(target = "purchaseOrderItemId", source = "purchaseOrderItem.id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "variantId", source = "productVariant.id")
    @Mapping(target = "variantName", source = "productVariant.name")
    GoodsReceiptItemDTO toItemDto(GoodsReceiptItem item);

    List<GoodsReceiptItemDTO> toItemDtoList(
            List<GoodsReceiptItem> items
    );

    default Integer sumReceived(GoodsReceipt receipt) {
        return sum(receipt, 0);
    }

    default Integer sumAccepted(GoodsReceipt receipt) {
        return sum(receipt, 1);
    }

    default Integer sumDamaged(GoodsReceipt receipt) {
        return sum(receipt, 2);
    }

    default Integer sumRejected(GoodsReceipt receipt) {
        return sum(receipt, 3);
    }

    default Integer sum(GoodsReceipt receipt, int field) {
        if (receipt.getItems() == null) {
            return 0;
        }

        return receipt.getItems().stream()
                .mapToInt(item -> {
                    Integer value = switch (field) {
                        case 0 -> item.getReceivedQuantity();
                        case 1 -> item.getAcceptedQuantity();
                        case 2 -> item.getDamagedQuantity();
                        case 3 -> item.getRejectedQuantity();
                        default -> 0;
                    };

                    return value == null ? 0 : value;
                })
                .sum();
    }
}