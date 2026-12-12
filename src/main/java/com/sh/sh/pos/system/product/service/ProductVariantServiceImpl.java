package com.sh.sh.pos.system.product.service;

import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

import com.sh.sh.pos.system.product.dto.request.GenerateVariantsRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantGenerationResultDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantsRequestDTO;
import com.sh.sh.pos.system.product.model.*;
import com.sh.sh.pos.system.product.repository.*;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.mapper.ProductVariantMapper;
import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;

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
    private final ProductStatusValidator productStatusValidator;
    private static final int ITEM_CODE_LENGTH = 8;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductOptionValueRepository optionValueRepository;
    private final ProductVariantMapper variantMapper;
    private final ProductOptionRepository optionRepository;
    private final SecurityUtil securityUtil;

    // CREATE VARIANT
    @Override
    @Transactional
    public ProductVariantDTO create(
            Long productId,
            ProductVariantsRequestDTO request) {

        Product product = findProductOrThrow(productId);

        securityUtil.checkAuthority(product);

        //Product must be active
        productStatusValidator.requireActive(product);

        //NormalizeValue
        String sku = normalizeRequired(request.getSku());
        String barcode = normalizeOptional(request.getBarcode());

        validateSkuUnique(product, sku);
        validateBarcodeUnique(product, barcode);

        //Create variant
        ProductVariant variant = variantMapper.toEntity(request, product);

        variant.setSku(sku);
        variant.setBarcode(barcode);
        variant.setItemCode(generateItemCode());

        // Resolve and validate option values.
        List<ProductVariantValue> values = buildVariantValues(
                request.getOptionValueIds(),
                variant,
                product
        );

        variant.setValues(values);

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

        Product product = variant.getProduct();

        securityUtil.checkAuthority(product);
        productStatusValidator.requireActive(product);

        // Validate and normalize SKU
        String sku = null;

        if (request.getSku() != null) {
            sku = normalizeRequired(request.getSku());

            if (variantRepository.existsByStoreIdAndSkuAndIdNot(
                    product.getStore().getId(),
                    sku,
                    variant.getId())) {

                throw new UserException(SKU_EXISTS);
            }
        }

        // Validate and normalize barcode
        String barcode = null;

        if (request.getBarcode() != null) {
            barcode = normalizeOptional(request.getBarcode());

            if (barcode != null
                    && variantRepository.existsByStoreIdAndBarcodeAndIdNot(
                    product.getStore().getId(),
                    barcode,
                    variant.getId())) {

                throw new UserException(BARCODE_EXISTS);
            }
        }

        // Map other fields
        variantMapper.updateEntity(request, variant);

        // Apply normalized values AFTER mapping
        if (request.getSku() != null) {
            variant.setSku(sku);
        }

        if (request.getBarcode() != null) {
            variant.setBarcode(barcode);
        }

        ProductVariant updated = variantRepository.save(variant);

        return variantMapper.toDTO(updated);
    }

    @Override
    @Transactional
    public ProductVariantGenerationResultDTO generateVariants(Long productId, GenerateVariantsRequestDTO request) {
        Product product = findProductOrThrow(productId);

        securityUtil.checkAuthority(product);
        productStatusValidator.requireActive(product);

        List<Long> optionIds = request.getOptionIds();

        // Reject duplicate option IDs
        Set<Long> uniqueOptionIds = new HashSet<>(optionIds);

        if (uniqueOptionIds.size() != optionIds.size()) {
            throw new UserException("Duplicate option IDs are not allowed.");
        }

        // Load selected options
        List<ProductOption> options =
                optionRepository.findAllById(uniqueOptionIds);

        if (options.size() != uniqueOptionIds.size()) {
            throw new ResourceNotFoundException(
                    "One or more product options were not found."
            );
        }

        // Validate options belong to this product
        for (ProductOption option : options) {
            if (!product.getId().equals(option.getProduct().getId())) {
                throw new UserException(
                        "Selected option does not belong to this product."
                );
            }
        }

        // Preserve request order
        Map<Long, ProductOption> optionMap = options.stream()
                .collect(Collectors.toMap(
                        ProductOption::getId,
                        option -> option
                ));

        List<List<ProductOptionValue>> valueGroups = new ArrayList<>();

        for (Long optionId : optionIds) {

            ProductOption option = optionMap.get(optionId);

            List<ProductOptionValue> values =
                    optionValueRepository.findByOption_IdOrderByIdAsc(optionId);

            if (values.isEmpty()) {
                throw new UserException(
                        "Option '" + option.getName()
                                + "' does not have any values."
                );
            }

            valueGroups.add(values);
        }

        // Generate all combinations
        List<List<ProductOptionValue>> combinations =
                new ArrayList<>();

        generateCombinations(
                valueGroups,
                0,
                new ArrayList<>(),
                combinations
        );

        List<ProductVariant> variants = new ArrayList<>();

        for (List<ProductOptionValue> combination : combinations) {

            ProductVariant variant = new ProductVariant();

            variant.setProduct(product);
            variant.setItemCode(generateItemCode());
            variant.setActive(true);

            List<ProductVariantValue> variantValues = new ArrayList<>();

            for (ProductOptionValue optionValue : combination) {

                ProductVariantValue variantValue =
                        new ProductVariantValue();

                variantValue.setVariant(variant);
                variantValue.setOptionValue(optionValue);

                variantValues.add(variantValue);
            }

            variant.setValues(variantValues);

            variants.add(variant);
        }

        List<ProductVariant> savedVariants =
                variantRepository.saveAll(variants);

        List<ProductVariantDTO> result =
                variantMapper.toDTOList(savedVariants);

        return ProductVariantGenerationResultDTO.builder()
                .totalGenerated(result.size())
                .variants(result)
                .build();
    }

    // GET ONE VARIANT
    @Override
    public ProductVariantDTO get(Long id) {

        ProductVariant variant = findVariantOrThrow(id);
        securityUtil.checkAuthority(variant.getProduct());
        return variantMapper.toDTO(variant);
    }

    // GET ALL VARIANTS FOR A PRODUCT
    @Override
    public List<ProductVariantDTO> getByProduct(Long productId) {

        Product product = findProductOrThrow(productId);

        securityUtil.checkAuthority(product);

        List<ProductVariant> variants =
                variantRepository.findByProductIdWithValues(product.getId());

        return variantMapper.toDTOList(variants);
    }

    // SOFT DELETE
    @Override
    @Transactional
    public void delete(Long id) {

        ProductVariant variant = findVariantOrThrow(id);

        Product product = variant.getProduct();

        securityUtil.checkAuthority(product);
        productStatusValidator.requireActive(product);

        if (Boolean.FALSE.equals(variant.getActive())) {
            throw new UserException("Product variant is already inactive.");
        }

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

        if (optionValueIds == null || optionValueIds.isEmpty()) {
            throw new UserException(
                    "At least one option value is required."
            );
        }

        Set<Long> uniqueIds = new HashSet<>(optionValueIds);

        if (uniqueIds.size() != optionValueIds.size()) {
            throw new UserException(
                    "Duplicate option value IDs are not allowed."
            );
        }

        if (uniqueIds.contains(null)) {
            throw new UserException(
                    "Option value ID cannot be null."
            );
        }

        List<ProductOptionValue> optionValues =
                optionValueRepository.findAllById(uniqueIds);

        if (optionValues.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException(
                    "One or more option values were not found."
            );
        }

        Set<Long> seenOptionIds = new HashSet<>();

        List<ProductVariantValue> result = new ArrayList<>();

        // Preserve the order requested by the client
        for (Long optionValueId : optionValueIds) {

            ProductOptionValue optionValue = optionValues.stream()
                    .filter(value -> value.getId().equals(optionValueId))
                    .findFirst()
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


    //Helper
    private void generateCombinations(
            List<List<ProductOptionValue>> groups,
            int index,
            List<ProductOptionValue> current,
            List<List<ProductOptionValue>> result) {

        if (index == groups.size()) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (ProductOptionValue value : groups.get(index)) {

            current.add(value);

            generateCombinations(
                    groups,
                    index + 1,
                    current,
                    result
            );

            current.remove(current.size() - 1);
        }
    }
}
