package com.sh.sh.pos.system.product.mapper;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductBatch;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.product.dto.ProductBatchDTO;

public class ProductBatchMapper {
        private ProductBatchMapper() {
        }

        public static ProductBatchDTO toDTO(ProductBatch batch) {

                return ProductBatchDTO.builder()
                                .id(batch.getId())
                                .branchId(batch.getBranch().getId())
                                .productId(batch.getProduct().getId())
                                .warehouseId(batch.getWarehouse() != null ? batch.getWarehouse().getId() : null)
                                .warehouseName(batch.getWarehouse() != null ? batch.getWarehouse().getName() : null)
                                .productName(
                                                batch.getProduct() != null
                                                                ? batch.getProduct().getName()
                                                                : null)

                                .batchNo(batch.getBatchNo())
                                .purchasePrice(batch.getPurchasePrice())
                                .supplierName(
                                                batch.getSupplier() != null
                                                                ? batch.getSupplier().getName()
                                                                : null)
                                .supplierId(
                                                batch.getSupplier() != null
                                                                ? batch.getSupplier().getId()
                                                                : null)
                                .quantity(batch.getQuantity())
                                .remainingQuantity(batch.getRemainingQuantity())
                                .expiryDate(batch.getExpiryDate())
                                .manufactureDate(batch.getManufactureDate())
                                .createdAt(batch.getCreatedAt())
                                .variantId(
                                                batch.getVariant() != null
                                                                ? batch.getVariant().getId()
                                                                : null)

                                .variantName(
                                                batch.getVariant() != null
                                                                ? batch.getVariant().getName()
                                                                : null)
                                .daysLeft(batch.getDaysLeft())
                                .expiryStatus(batch.getExpiryStatus())
                                .build();
        }

        public static ProductBatch toEntity(
                        ProductBatchDTO dto,
                        Product product,
                        Branch branch,
                        Supplier supplier,
                        ProductVariant variant,
                        Warehouse warehouse
                ) {

                ProductBatch batch = new ProductBatch();

                batch.setProduct(product);
                batch.setBranch(branch);
                batch.setSupplier(supplier);
                batch.setVariant(variant);
                batch.setBatchNo(dto.getBatchNo());
                batch.setPurchasePrice(dto.getPurchasePrice());
                batch.setQuantity(dto.getQuantity());
                batch.setRemainingQuantity(dto.getQuantity());
                batch.setExpiryDate(dto.getExpiryDate());
                batch.setManufactureDate(dto.getManufactureDate());
                batch.setWarehouse(warehouse);
                return batch;
        }

}
