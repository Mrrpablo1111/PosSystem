package com.sh.sh.pos.system.product.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.sh.sh.pos.system.product.dto.request.ProductVariantUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantsRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.mapper.ProductVariantMapper;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.product.model.ProductVariantValue;
import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;
import com.sh.sh.pos.system.product.repository.ProductOptionValueRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantValueRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductVariantServiceImpl implements ProductVariantService {


    private static final String SKU_EXISTS = "SKU already exists in this store.";
    private static final String BARCODE_EXISTS = "Barcode already exists in this store.";

    private static final String ITEM_CODE_PREFIX = "IC-";
    private static final String ITEM_CODE_CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final int ITEM_CODE_LENGTH = 8;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductOptionValueRepository optionValueRepository;
    private final ProductVariantMapper variantMapper;

    // CREATE VARIANT
    @Override
    @Transactional
    public ProductVariantDTO create(
            Long productId,
            ProductVariantsRequestDTO request) {

        Product product = findProductOrThrow(productId);

        // TODO: Verify that the authenticated user is allowed
        // to manage this product's store before continuing.

        String sku = normalizeRequired(request.getSku());
        String barcode = normalizeOptional(request.getBarcode());

        validateSkuUnique(product, sku);
        validateBarcodeUnique(product, barcode);

        ProductVariant variant = variantMapper.toEntity(request, product);

        variant.setSku(sku);
        variant.setBarcode(barcode);
        variant.setItemCode(generateItemCode());

        // Resolve and validate option values.
        variant.setValues(
                buildVariantValues(
                        request.getOptionValueIds(),
                        variant,
                        product
                )
        );

        ProductVariant saved = variantRepository.save(variant);

        return variantMapper.toDTO(saved);
    }

    // UPDATE VARIANT
    @Override
    @Transactional
    public ProductVariantDTO update(
            Long id,
            ProductVariantUpdateRequestDTO request) {

        ProductVariant variant = findVariantOrThrow(id);

        // TODO: Verify that the authenticated user is allowed
        // to manage variant.getProduct().getStore().

        Product product = variant.getProduct();

        if (request.getSku() != null) {
            String sku = normalizeRequired(request.getSku());

            if (variantRepository.existsByStoreIdAndSkuAndIdNot(
                    product.getStore().getId(),
                    sku,
                    variant.getId())) {
                throw new UserException(SKU_EXISTS);
            }
        }

        if (request.getBarcode() != null) {
            String barcode = normalizeOptional(request.getBarcode());

            if (barcode != null
                    && variantRepository.existsByStoreIdAndBarcodeAndIdNot(
                    product.getStore().getId(),
                    barcode,
                    variant.getId())) {
                throw new UserException(BARCODE_EXISTS);
            }

            // Allows the barcode to be cleared with an empty string.
            variant.setBarcode(barcode);
        }

        variantMapper.updateEntity(request, variant);

        // Keep normalized SKU after mapping.
        if (request.getSku() != null) {
            variant.setSku(normalizeRequired(request.getSku()));
        }

        ProductVariant updated = variantRepository.save(variant);

        return variantMapper.toDTO(updated);
    }

    // GET ONE VARIANT
    @Override
    public ProductVariantDTO get(Long id) {

        ProductVariant variant = findVariantOrThrow(id);

        // TODO: Verify that the authenticated user can access its store.

        return variantMapper.toDTO(variant);
    }

    // GET ALL VARIANTS FOR A PRODUCT
    @Override
    public List<ProductVariantDTO> getByProduct(Long productId) {

        Product product = findProductOrThrow(productId);

        // TODO: Verify that the authenticated user can access this product.

        List<ProductVariant> variants =
                variantRepository.findByProductIdWithValues(product.getId());

        return variantMapper.toDTOList(variants);
    }

    // SOFT DELETE
    @Override
    @Transactional
    public void delete(Long id) {

        ProductVariant variant = findVariantOrThrow(id);

        // TODO: Verify that the authenticated user can manage its store.

        // Preserve historical sales and inventory references.
        variant.setActive(false);

        variantRepository.save(variant);
    }

    // HELPERS

    private Product findProductOrThrow(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId
                ));
    }

    private ProductVariant findVariantOrThrow(Long id) {

        return variantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Variant not found with id: " + id
                ));
    }

    private void validateSkuUnique(Product product, String sku) {

        Long storeId = product.getStore().getId();

        if (variantRepository.existsByStoreIdAndSku(storeId, sku)) {
            throw new UserException(SKU_EXISTS);
        }
    }

    private void validateBarcodeUnique(Product product, String barcode) {

        if (barcode == null) {
            return;
        }

        Long storeId = product.getStore().getId();

        if (variantRepository.existsByStoreIdAndBarcode(storeId, barcode)) {
            throw new UserException(BARCODE_EXISTS);
        }
    }

    private List<ProductVariantValue> buildVariantValues(
            List<Long> optionValueIds,
            ProductVariant variant,
            Product product) {

        List<ProductVariantValue> result = new ArrayList<>();

        if (optionValueIds == null || optionValueIds.isEmpty()) {
            return result;
        }

        Set<Long> seenValueIds = new HashSet<>();
        Set<Long> seenOptionIds = new HashSet<>();

        for (Long optionValueId : optionValueIds) {

            if (!seenValueIds.add(optionValueId)) {
                throw new UserException(
                        "Duplicate option value ID: " + optionValueId
                );
            }

            ProductOptionValue optionValue =
                    optionValueRepository.findById(optionValueId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Option value not found: " + optionValueId
                            ));

            if (optionValue.getOption() == null
                    || optionValue.getOption().getProduct() == null
                    || !product.getId().equals(
                    optionValue.getOption().getProduct().getId())) {

                throw new UserException(
                        "Option value does not belong to this product."
                );
            }

            Long optionId = optionValue.getOption().getId();

            if (!seenOptionIds.add(optionId)) {
                throw new UserException(
                        "Only one value is allowed for each product option."
                );
            }

            ProductVariantValue variantValue = new ProductVariantValue();

            variantValue.setVariant(variant);
            variantValue.setOptionValue(optionValue);

            result.add(variantValue);
        }

        return result;
    }

    private String generateItemCode() {

        String candidate;

        do {
            StringBuilder code = new StringBuilder(ITEM_CODE_PREFIX);

            for (int i = 0; i < ITEM_CODE_LENGTH; i++) {
                int index = RANDOM.nextInt(ITEM_CODE_CHARACTERS.length());
                code.append(ITEM_CODE_CHARACTERS.charAt(index));
            }

            candidate = code.toString();

        } while (variantRepository.existsByItemCode(candidate));

        return candidate;
    }

    private String normalizeRequired(String value) {

        if (!StringUtils.hasText(value)) {
            throw new UserException("SKU is required.");
        }

        return value.trim();
    }

    private String normalizeOptional(String value) {

        if (!StringUtils.hasText(value)) {
            return null;
        }

        return value.trim();
    }
}
