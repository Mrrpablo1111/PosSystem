package com.sh.sh.pos.system.barcode.service;


import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.sh.sh.pos.system.domain.BarcodeFormat;
import com.sh.sh.pos.system.domain.BarcodeSource;
import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeUpdateRequest;
import com.sh.sh.pos.system.product.service.ProductStatusValidator;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.user.model.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.barcode.mapper.ProductBarcodeMapper;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.barcode.model.ProductBarcode;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.barcode.dto.response.ProductBarcodeDTO;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.barcode.repository.ProductBarcodeRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductBarcodeServiceImpl implements ProductBarcodeService {

    private final ProductBarcodeRepository barcodeRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductStatusValidator productStatusValidator;
    private final ProductBarcodeMapper barcodeMapper;
    private final SecurityUtil securityUtil;

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------

    @Override
    public ProductBarcodeDTO create(ProductBarcodeCreateRequest request) {

        if (request == null) {
            throw new UserException("Barcode request is required");
        }

        String barcode = normalizeBarcode(request.getBarcode());

        Product product = findProductOrThrow(request.getProductId());

        validateProductForManagement(product);

        ProductVariant variant =
                resolveVariant(request.getVariantId(), product);

        Long storeId = getProductStoreId(product);

        validateBarcodeUnique(barcode, storeId, null);

        ProductBarcode entity = barcodeMapper.toEntity(
                request,
                product,
                variant
        );

        if (entity == null) {
            throw new UserException("Unable to create barcode");
        }
        entity.setStoreId(product.getStore().getId());
        entity.setFormat(parseFormat(request.getFormat()));
        entity.setProduct(product);
        entity.setVariant(variant);
        entity.setBarcode(barcode);
        entity.setSource(parseSource(request.getSource()));

        // Apply explicit defaults instead of relying on mapper behavior.
        if (entity.getActive() == null) {
            entity.setActive(true);
        }

        if (entity.getPrimary() == null) {
            entity.setPrimary(false);
        }

        if (Boolean.TRUE.equals(entity.getPrimary())
                && !Boolean.TRUE.equals(entity.getActive())) {
            throw new UserException(
                    "An inactive barcode cannot be primary"
            );
        }

        // Only one primary barcode per product or variant.
        if (Boolean.TRUE.equals(entity.getPrimary())) {
            clearPrimaryFlag(
                    product.getId(),
                    variant != null ? variant.getId() : null,
                    null
            );
        }

        ProductBarcode saved = barcodeRepository.save(entity);

        return barcodeMapper.toDTO(saved);
    }

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    @Override
    public ProductBarcodeDTO update(
            Long id,
            ProductBarcodeUpdateRequest request
    ) {

        if (request == null) {
            throw new UserException("Update request is required");
        }

        ProductBarcode entity = findBarcodeOrThrow(id);

        Product product = entity.getProduct();
        ProductVariant variant = entity.getVariant();

        securityUtil.checkAuthority(product);

        /*
         * Safe operations are allowed even if the product or variant
         * is inactive:
         * - deactivate barcode
         * - remove primary status
         *
         * Actual modifications and reactivation require active
         * product and variant.
         */
        boolean modifyingBarcode =
                request.getBarcode() != null
                        || request.getSource() != null
                        || request.getNote() != null
                        || Boolean.TRUE.equals(request.getActive())
                        || Boolean.TRUE.equals(request.getPrimary());

        if (modifyingBarcode) {
            productStatusValidator.requireActive(product);
            validateSellableVariant(variant);
        }

        // Update barcode only when supplied.
        if (request.getBarcode() != null) {

            String newBarcode = normalizeBarcode(request.getBarcode());

            if (!newBarcode.equals(entity.getBarcode())) {

                validateBarcodeUnique(
                        newBarcode,
                        getProductStoreId(product),
                        entity.getId()
                );

                entity.setBarcode(newBarcode);
            }
        }

        if (request.getSource() != null) {
            entity.setSource(parseSource(request.getSource()));
        }

        if (request.getNote() != null) {
            entity.setNote(request.getNote().trim());
        }

        // Deactivation also removes primary status.
        if (Boolean.FALSE.equals(request.getActive())) {
            entity.setActive(false);
            entity.setPrimary(false);
        } else if (Boolean.TRUE.equals(request.getActive())) {
            entity.setActive(true);
        }

        // Remove primary status when requested.
        if (Boolean.FALSE.equals(request.getPrimary())) {
            entity.setPrimary(false);
        }

        // Set primary status when requested.
        if (Boolean.TRUE.equals(request.getPrimary())) {

            if (!Boolean.TRUE.equals(entity.getActive())) {
                throw new UserException(
                        "An inactive barcode cannot be primary"
                );
            }

            clearPrimaryFlag(
                    product.getId(),
                    variant != null ? variant.getId() : null,
                    entity.getId()
            );

            entity.setPrimary(true);
        }

        // JPA dirty checking persists the managed entity.
        return barcodeMapper.toDTO(entity);
    }

    // ---------------------------------------------------------
    // DELETE - SOFT DEACTIVATION
    // ---------------------------------------------------------

    @Override
    public void delete(Long id) {

        ProductBarcode entity = findBarcodeOrThrow(id);

        securityUtil.checkAuthority(entity.getProduct());

        entity.setActive(false);
        entity.setPrimary(false);
    }

    // ---------------------------------------------------------
    // READ
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ProductBarcodeDTO> getByProduct(Long productId) {

        Product product = findProductOrThrow(productId);

        securityUtil.checkAuthority(product);

        return barcodeRepository
                .findByProductIdOrderByPrimaryDescCreatedAtAsc(productId)
                .stream()
                .map(barcodeMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductBarcodeDTO> getByVariant(Long variantId) {

        ProductVariant variant = findVariantOrThrow(variantId);

        securityUtil.checkAuthority(variant.getProduct());

        return barcodeRepository.findByVariantId(variantId)
                .stream()
                .map(barcodeMapper::toDTO)
                .toList();
    }

    // ---------------------------------------------------------
    // PRIMARY BARCODE MANAGEMENT
    // ---------------------------------------------------------

    private void clearPrimaryFlag(
            Long productId,
            Long variantId,
            Long excludeId
    ) {

        List<ProductBarcode> siblings = variantId != null
                ? barcodeRepository.findByProductIdAndVariantId(
                productId,
                variantId
        )
                : barcodeRepository.findByProduct_IdAndVariantIsNull(
                productId
        );

        siblings.stream()
                .filter(b -> !Objects.equals(b.getId(), excludeId))
                .filter(b -> Boolean.TRUE.equals(b.getPrimary()))
                .forEach(b -> b.setPrimary(false));
    }

    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private void validateProductForManagement(Product product) {

        securityUtil.checkAuthority(product);

        productStatusValidator.requireActive(product);
    }

    private void validateSellableVariant(ProductVariant variant) {

        if (variant == null) {
            return;
        }

        if (!Boolean.TRUE.equals(variant.getActive())) {
            throw new UserException(
                    "Cannot modify a barcode for an inactive variant"
            );
        }
    }

    private ProductVariant resolveVariant(
            Long variantId,
            Product product
    ) {

        if (variantId == null) {
            return null;
        }

        ProductVariant variant = findVariantOrThrow(variantId);

        if (!Objects.equals(
                variant.getProduct().getId(),
                product.getId()
        )) {
            throw new UserException(
                    "Variant does not belong to this product"
            );
        }

        validateSellableVariant(variant);

        return variant;
    }

    private void validateBarcodeUnique(
            String barcode,
            Long storeId,
            Long excludeId
    ) {

        boolean existsInRegistry = excludeId == null
                ? barcodeRepository.existsByStoreIdAndBarcode(
                storeId,
                barcode
        )
                : barcodeRepository.existsByStoreIdAndBarcodeAndIdNot(
                storeId,
                barcode,
                excludeId
        );

        boolean existsInVariant =
                variantRepository.existsByStoreIdAndBarcode(
                        storeId,
                        barcode
                );

        boolean existsInProduct =
                productRepository.existsByStoreIdAndBarcode(
                        storeId,
                        barcode
                );

        if (existsInRegistry || existsInVariant || existsInProduct) {
            throw new UserException(
                    "Barcode '" + barcode + "' is already in use"
            );
        }
    }

    // ---------------------------------------------------------
    // CONVERSION / NORMALIZATION
    // ---------------------------------------------------------

    private BarcodeSource parseSource(String raw) {

        if (raw == null || raw.isBlank()) {
            throw new UserException("Barcode source is required");
        }

        try {
            return BarcodeSource.valueOf(
                    raw.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException ex) {
            throw new UserException(
                    "Invalid barcode source: " + raw
            );
        }
    }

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

    private BarcodeFormat parseFormat(BarcodeFormat format) {

        if (format == null) {
            return BarcodeFormat.CODE_128;
        }

        return format;
    }
    private Long getProductStoreId(Product product) {

        if (product.getStore() == null
                || product.getStore().getId() == null) {
            throw new UserException(
                    "Product is not assigned to a store"
            );
        }

        return product.getStore().getId();
    }

    // ---------------------------------------------------------
    // ENTITY LOOKUPS
    // ---------------------------------------------------------

    private Product findProductOrThrow(Long id) {

        if (id == null) {
            throw new UserException("Product ID is required");
        }

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );
    }

    private ProductVariant findVariantOrThrow(Long id) {

        if (id == null) {
            throw new UserException("Variant ID is required");
        }

        return variantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product variant not found with ID: " + id
                        )
                );
    }

    private ProductBarcode findBarcodeOrThrow(Long id) {

        if (id == null) {
            throw new UserException("Barcode ID is required");
        }

        return barcodeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product barcode not found with ID: " + id
                        )
                );
    }
}
