package com.sh.sh.pos.system.product.service;


import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.sh.sh.pos.system.domain.BarcodeSource;
import com.sh.sh.pos.system.product.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductBarcodeUpdateRequest;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.user.model.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.mapper.ProductBarcodeMapper;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductBarcode;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.product.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.product.dto.response.ProductBarcodeDTO;
import com.sh.sh.pos.system.inventory.repository.InventoryRepository;
import com.sh.sh.pos.system.product.repository.ProductBarcodeRepository;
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
    private final InventoryRepository inventoryRepository;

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

        securityUtil.checkAuthority(product);

        ProductVariant variant =
                resolveVariant(request.getVariantId(), product);

        validateBarcodeUnique(
                barcode,
                product.getStore().getId(),
                null
        );

        ProductBarcode entity = barcodeMapper.toEntity(
                request,
                product,
                variant
        );

        entity.setBarcode(barcode);
        entity.setSource(parseSource(request.getSource()));

        // Inactive barcodes cannot be primary.
        if (Boolean.FALSE.equals(entity.getActive())) {
            entity.setPrimary(false);
        }

        if (Boolean.TRUE.equals(entity.getPrimary())) {
            clearPrimaryFlag(product.getId(),
                    variant != null ? variant.getId() : null,
                    null);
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

        securityUtil.checkAuthority(entity.getProduct());

        // Update barcode only when supplied.
        if (request.getBarcode() != null) {

            String newBarcode = normalizeBarcode(request.getBarcode());

            if (!newBarcode.equals(entity.getBarcode())) {

                validateBarcodeUnique(
                        newBarcode,
                        entity.getProduct().getStore().getId(),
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

        // Deactivating a barcode also removes its primary status.
        if (Boolean.FALSE.equals(request.getActive())) {
            entity.setActive(false);
            entity.setPrimary(false);
        } else if (Boolean.TRUE.equals(request.getActive())) {
            entity.setActive(true);
        }

        if (Boolean.FALSE.equals(request.getPrimary())) {
            entity.setPrimary(false);
        }

        if (Boolean.TRUE.equals(request.getPrimary())) {

            if (!Boolean.TRUE.equals(entity.getActive())) {
                throw new UserException(
                        "An inactive barcode cannot be primary"
                );
            }

            clearPrimaryFlag(
                    entity.getProduct().getId(),
                    entity.getVariant() != null
                            ? entity.getVariant().getId()
                            : null,
                    entity.getId()
            );

            entity.setPrimary(true);
        }

        // Managed entity is updated by JPA dirty checking.
        return barcodeMapper.toDTO(entity);
    }

    // ---------------------------------------------------------
    // DELETE (SOFT DEACTIVATION)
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
    // POS BARCODE LOOKUP
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public BarcodeLookupDTO lookup(String rawBarcode) {

        String barcode = normalizeBarcode(rawBarcode);

        // Priority 1: Barcode registry.
        var registered =
                barcodeRepository.findByBarcodeAndActiveTrue(barcode);

        if (registered.isPresent()) {

            ProductBarcode pb = registered.get();

            securityUtil.checkAuthority(pb.getProduct());

            return buildLookup(
                    barcode,
                    "PRODUCT_BARCODE",
                    pb.getSource() != null
                            ? pb.getSource().name()
                            : null,
                    pb.getProduct(),
                    pb.getVariant()
            );
        }



        // Priority 2: Legacy variant barcode.
        Long storeId = getCurrentStoreId();

        Optional<ProductVariant> variantResult =
                variantRepository.findByStoreIdAndBarcode(storeId, barcode);

        if (variantResult.isPresent()) {

            ProductVariant variant = variantResult.get();
            Product product = variant.getProduct();

            securityUtil.checkAuthority(product);

            return buildLookup(
                    barcode,
                    "VARIANT",
                    null,
                    product,
                    variant
            );
        }


        // Priority 3: Legacy product barcode.
        Product product = productRepository
                .findByStoreIdAndBarcode(storeId, barcode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No product found for barcode: " + barcode
                        )
                );

        securityUtil.checkAuthority(product);

        return buildLookup(
                barcode,
                "PRODUCT",
                null,
                product,
                null
        );
    }

    // ---------------------------------------------------------
    // HELPERS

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
                .filter(b -> excludeId == null
                        || !b.getId().equals(excludeId))
                .filter(b -> Boolean.TRUE.equals(b.getPrimary()))
                .forEach(b -> b.setPrimary(false));
    }

    private ProductVariant resolveVariant(
            Long variantId,
            Product product
    ) {

        if (variantId == null) {
            return null;
        }

        ProductVariant variant = findVariantOrThrow(variantId);

        if (!variant.getProduct().getId().equals(product.getId())) {
            throw new UserException(
                    "Variant does not belong to this product"
            );
        }

        return variant;
    }

    private BarcodeSource parseSource(String raw) {

        if (raw == null || raw.isBlank()) {
            return BarcodeSource.INTERNAL;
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

        return variantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product variant not found with ID: " + id
                        )
                );
    }

    private ProductBarcode findBarcodeOrThrow(Long id) {

        return barcodeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product barcode not found with ID: " + id
                        )
                );
    }

    private BarcodeLookupDTO buildLookup(
            String barcode,
            String resolvedFrom,
            String barcodeSource,
            Product product,
            ProductVariant variant
    ) {

        return BarcodeLookupDTO.builder()
                .barcode(barcode)
                .resolvedFrom(resolvedFrom)
                .barcodeSource(barcodeSource)
                .productId(product.getId())
                .productName(product.getName())
                .variantId(variant != null ? variant.getId() : null)
                .variantName(variant != null ? variant.getName() : null)
                .sku(variant != null
                        ? variant.getSku()
                        : product.getSku())
                .sellingPrice(
                        variant != null && variant.getSellingPrice() != null
                                ? variant.getSellingPrice()
                                : product.getSellingPrice()
                )
                .costPrice(
                        variant != null && variant.getCostPrice() != null
                                ? variant.getCostPrice()
                                : product.getCostPrice()
                )
                .image(product.getImage())
                .currentStock(
                        inventoryRepository.sumQuantityForItem(
                                product.getId(),
                                variant != null ? variant.getId() : null
                        )
                )
                .build();
    }

    private void validateBarcodeUnique(
            String barcode,
            Long storeId,
            Long excludeId
    ) {

        boolean existsInRegistry = excludeId == null
                ? barcodeRepository.existsByBarcode(barcode)
                : barcodeRepository.existsByBarcodeAndIdNot(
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
    private Long getCurrentStoreId() {
        User currentUser = securityUtil.getCurrentUser();

        if (currentUser.getStore() == null) {
            throw new AccessDeniedException(
                    "You are not assigned to a store"
            );
        }

        return currentUser.getStore().getId();
    }
}
