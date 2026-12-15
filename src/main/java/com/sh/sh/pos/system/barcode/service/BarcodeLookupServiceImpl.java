package com.sh.sh.pos.system.barcode.service;

import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.barcode.model.ProductBarcode;
import com.sh.sh.pos.system.barcode.repository.ProductBarcodeRepository;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.product.service.ProductStatusValidator;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.warehouse.model.Warehouse;
import com.sh.sh.pos.system.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BarcodeLookupServiceImpl implements BarcodeLookupService {

    private final ProductBarcodeRepository barcodeRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;

    private final ProductStatusValidator productStatusValidator;
    private final SecurityUtil securityUtil;

    @Override
    public BarcodeLookupDTO lookup(String rawBarcode, Long requestedWarehouseId) {

        String barcode = normalizeBarcode(rawBarcode);

        User currentUser = securityUtil.getCurrentUser();

        Long storeId = getCurrentStoreId(currentUser);


        Long warehouseId = getCurrentSellingWarehouseId(
                currentUser,
                requestedWarehouseId
        );

        // 1. Registered barcode
        Optional<ProductBarcode> registered =
                barcodeRepository.findByStoreIdAndBarcodeAndActiveTrue(
                        storeId,
                        barcode
                );

        if (registered.isPresent()) {

            ProductBarcode productBarcode = registered.get();

            Product product = productBarcode.getProduct();
            ProductVariant variant = productBarcode.getVariant();

            validateSellableProduct(product);
            validateSellableVariant(variant);

            return buildLookup(
                    barcode,
                    "PRODUCT_BARCODE",
                    productBarcode.getSource() != null
                            ? productBarcode.getSource().name()
                            : null,
                    product,
                    variant,
                    warehouseId
            );
        }

        // 2. Legacy variant barcode
        Optional<ProductVariant> variantResult =
                variantRepository.findByStoreIdAndBarcode(
                        storeId,
                        barcode
                );

        if (variantResult.isPresent()) {

            ProductVariant variant = variantResult.get();

            Product product = variant.getProduct();

            validateSellableProduct(product);
            validateSellableVariant(variant);

            return buildLookup(
                    barcode,
                    "VARIANT",
                    null,
                    product,
                    variant,
                    warehouseId
            );
        }

        // 3. Legacy product barcode
        Product product = productRepository
                .findByStoreIdAndBarcode(storeId, barcode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No product found for barcode: " + barcode
                        )
                );

        validateSellableProduct(product);

        return buildLookup(
                barcode,
                "PRODUCT",
                null,
                product,
                null,
                warehouseId
        );
    }

    // ---------------------------------------------------------
    // BUILD LOOKUP RESPONSE
    // ---------------------------------------------------------

    private BarcodeLookupDTO buildLookup(
            String barcode,
            String resolvedFrom,
            String barcodeSource,
            Product product,
            ProductVariant variant,
            Long warehouseId
    ) {

        Long availableStock = inventoryRepository.getAvailableStock(
                product.getId(),
                variant != null ? variant.getId() : null,
                warehouseId
        );

        return BarcodeLookupDTO.builder()
                .barcode(barcode)
                .resolvedFrom(resolvedFrom)
                .barcodeSource(barcodeSource)
                .productId(product.getId())
                .productName(product.getName())
                .variantId(variant != null ? variant.getId() : null)
                .variantName(variant != null ? variant.getName() : null)
                .sku(
                        variant != null && variant.getSku() != null
                                ? variant.getSku()
                                : product.getSku()
                )
                .sellingPrice(
                        variant != null && variant.getSellingPrice() != null
                                ? variant.getSellingPrice()
                                : product.getSellingPrice()
                )
                .image(product.getImage())
                .currentStock(availableStock)
                .build();
    }

    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private void validateSellableProduct(Product product) {

        securityUtil.checkAuthority(product);

        productStatusValidator.requireActive(product);
    }

    private void validateSellableVariant(ProductVariant variant) {

        if (variant == null) {
            return;
        }

        if (!Boolean.TRUE.equals(variant.getActive())) {
            throw new UserException(
                    "This product variant is inactive and cannot be sold"
            );
        }
    }

    // ---------------------------------------------------------
    // STORE RESOLUTION
    // ---------------------------------------------------------

    private Long getCurrentStoreId(User currentUser) {

        if (currentUser == null || currentUser.getStore() == null) {
            throw new AccessDeniedException(
                    "You are not assigned to a store"
            );
        }

        return currentUser.getStore().getId();
    }

    // ---------------------------------------------------------
    // WAREHOUSE RESOLUTION
    // ---------------------------------------------------------

    private Long getCurrentSellingWarehouseId(
            User currentUser,
            Long requestedWarehouseId
    ) {
        if (currentUser.getBranch() != null) {
            Long branchId = currentUser.getBranch().getId();

            Warehouse warehouse = warehouseRepository
                    .findByBranchIdAndIsDefaultTrueAndActiveTrue(branchId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No active default warehouse found for this branch"
                    ));

            return warehouse.getId();
        }

        if (requestedWarehouseId == null) {
            throw new IllegalArgumentException(
                    "Please select a selling warehouse"
            );
        }

        // Verify that the warehouse belongs to the current user's store.
        Warehouse warehouse = warehouseRepository
                .findByIdAndBranchStoreIdAndActiveTrue(
                        requestedWarehouseId,
                        currentUser.getStore().getId()
                )
                .orElseThrow(() -> new AccessDeniedException(
                        "Warehouse does not belong to your store"
                ));

        return warehouse.getId();
    }

    // ---------------------------------------------------------
    // BARCODE NORMALIZATION
    // ---------------------------------------------------------

    private String normalizeBarcode(String barcode) {

        if (barcode == null || barcode.isBlank()) {
            throw new UserException("Barcode is required");
        }

        String normalized = barcode.trim();

        if (normalized.length() > 64) {
            throw new UserException(
                    "Barcode cannot exceed 64 characters"
            );
        }

        return normalized;
    }
}
