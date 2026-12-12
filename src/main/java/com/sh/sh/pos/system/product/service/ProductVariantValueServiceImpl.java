package com.sh.sh.pos.system.product.service;

import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;
import com.sh.sh.pos.system.product.mapper.ProductVariantValueMapper;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.product.model.ProductVariantValue;
import com.sh.sh.pos.system.product.repository.ProductOptionValueRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantValueRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductVariantValueServiceImpl implements ProductVariantValueService {

    private final ProductVariantRepository variantRepository;
    private final ProductOptionValueRepository optionValueRepository;
    private final ProductVariantValueRepository variantValueRepository;
    private final ProductVariantValueMapper variantValueMapper;
    private final SecurityUtil securityUtil;
    private final ProductStatusValidator productStatusValidator;


    @Override
    public void addValues(Long variantId, List<Long> optionValueIds) {

        // 1. Validate input
        if (variantId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Variant ID is required"
            );
        }

        if (optionValueIds == null || optionValueIds.isEmpty()) {
            return;
        }

        // 2. Remove null IDs and reject invalid input
        if (optionValueIds.stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Option value IDs cannot contain null values"
            );
        }

        // 3. Reject duplicate IDs in the request
        Set<Long> requestedIds = new LinkedHashSet<>(optionValueIds);

        if (requestedIds.size() != optionValueIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate option value IDs are not allowed"
            );
        }

        // 4. Find variant
        ProductVariant variant = findVariantOrThrow(variantId);

        // 5. Check authorization
        securityUtil.checkAuthority(variant.getProduct());

        productStatusValidator.requireActive(variant.getProduct());

        // 6. Retrieve existing relationships
        List<ProductVariantValue> existingValues =
                variantValueRepository
                        .findWithOptionDetailsByVariantId(variantId);

        Set<Long> existingOptionIds = new HashSet<>();
        Set<Long> existingOptionValueIds = new HashSet<>();

        for (ProductVariantValue existing : existingValues) {

            ProductOptionValue optionValue = existing.getOptionValue();

            existingOptionValueIds.add(optionValue.getId());
            existingOptionIds.add(optionValue.getOption().getId());
        }

        // 7. Retrieve all requested option values
        List<ProductOptionValue> optionValues =
                optionValueRepository.findAllById(requestedIds);

        if (optionValues.size() != requestedIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more option values were not found"
            );
        }

        // 8. Build lookup map
        Map<Long, ProductOptionValue> optionValueMap = new HashMap<>();

        for (ProductOptionValue optionValue : optionValues) {
            optionValueMap.put(optionValue.getId(), optionValue);
        }

        // 9. Validate and build relationships
        List<ProductVariantValue> newValues = new ArrayList<>();

        for (Long optionValueId : requestedIds) {

            ProductOptionValue optionValue =
                    optionValueMap.get(optionValueId);

            // Ensure option value belongs to the same product
            Long optionProductId = optionValue.getOption()
                    .getProduct()
                    .getId();

            Long variantProductId = variant.getProduct().getId();

            if (!Objects.equals(optionProductId, variantProductId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Option value does not belong to this product"
                );
            }

            Long optionId = optionValue.getOption().getId();

            // Prevent adding the same option value again
            if (existingOptionValueIds.contains(optionValueId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Option value is already assigned to this variant"
                );
            }

            // Prevent selecting multiple values from the same option
            if (!existingOptionIds.add(optionId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A variant can only have one value per option"
                );
            }

            ProductVariantValue variantValue =
                    new ProductVariantValue();

            variantValue.setVariant(variant);
            variantValue.setOptionValue(optionValue);

            newValues.add(variantValue);

            existingOptionValueIds.add(optionValueId);
        }

        // 10. Save relationships
        variantValueRepository.saveAll(newValues);

        // 11. Synchronize the in-memory variant collection
        List<ProductVariantValue> allValues =
                new ArrayList<>(variant.getValues());

        allValues.addAll(newValues);
        variant.setValues(allValues);
    }

    /**
     * Retrieve selected option values for a variant.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantValueDTO> findByVariant(Long variantId) {

        // 1. Find variant
        ProductVariant variant = findVariantOrThrow(variantId);

        // 2. Check authorization
        securityUtil.checkAuthority(variant.getProduct());

        // 3. Retrieve relationships with option details
        List<ProductVariantValue> values =
                variantValueRepository
                        .findWithOptionDetailsByVariantId(variantId);

        // 4. Convert entities to response DTOs
        return variantValueMapper.toDTOList(values);
    }

    /**
     * Find variant or throw an exception.
     */
    private ProductVariant findVariantOrThrow(Long variantId) {

        return variantRepository.findById(variantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product variant not found"
                ));
    }

}
