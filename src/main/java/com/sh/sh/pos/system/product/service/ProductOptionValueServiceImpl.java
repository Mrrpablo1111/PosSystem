package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductOptionValueCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionValueUpdateRequest;
import com.sh.sh.pos.system.product.repository.ProductVariantValueRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.mapper.ProductOptionValueMapper;
import com.sh.sh.pos.system.product.model.ProductOption;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;
import com.sh.sh.pos.system.product.repository.ProductOptionRepository;
import com.sh.sh.pos.system.product.repository.ProductOptionValueRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductOptionValueServiceImpl implements ProductOptionValueService {

    private final ProductOptionRepository productOptionRepository;
    private final ProductOptionValueRepository productOptionValueRepository;
    private final ProductVariantValueRepository productVariantValueRepository;

    private final ProductOptionValueMapper productOptionValueMapper;
    private final SecurityUtil securityUtil;
    private final ProductStatusValidator productStatusValidator;

    /**
     * Create a value under an existing product option.
     */
    @Override
    public ProductOptionValueDTO create(
            Long optionId,
            ProductOptionValueCreateRequest request
    ) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());
        productStatusValidator.requireActive(option.getProduct());

        String normalizedValue = normalizeValue(request.value());

        validateDuplicateValue(optionId, normalizedValue);

        ProductOptionValue value = productOptionValueMapper.toEntity(
                new ProductOptionValueCreateRequest(normalizedValue),
                option
        );

        ProductOptionValue savedValue =
                productOptionValueRepository.save(value);

        return productOptionValueMapper.toDTO(savedValue);
    }

    /**
     * Update an existing value under the specified option.
     */
    @Override
    public ProductOptionValueDTO update(
            Long optionId,
            Long valueId,
            ProductOptionValueUpdateRequest request
    ) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());
        productStatusValidator.requireActive(option.getProduct());

        ProductOptionValue value =
                findValueUnderOptionOrThrow(option, valueId);

        String normalizedValue = normalizeValue(request.value());

        boolean duplicate =
                productOptionValueRepository
                        .existsByOption_IdAndValueIgnoreCaseAndIdNot(
                                optionId,
                                normalizedValue,
                                valueId
                        );

        if (duplicate) {
            throw new UserException(
                    "This value already exists for the selected option"
            );
        }

        productOptionValueMapper.updateEntity(
                new ProductOptionValueUpdateRequest(normalizedValue),
                value
        );

        ProductOptionValue updatedValue =
                productOptionValueRepository.save(value);

        return productOptionValueMapper.toDTO(updatedValue);
    }

    /**
     * Delete a value under the specified option.
     *
     * A value cannot be deleted while a product variant references it.
     */
    @Override
    public void delete(Long optionId, Long valueId) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());
        productStatusValidator.requireActive(option.getProduct());

        ProductOptionValue value =
                findValueUnderOptionOrThrow(option, valueId);

        boolean isUsedByVariant =
                productVariantValueRepository.existsByOptionValue_Id(
                        valueId
                );

        if (isUsedByVariant) {
            throw new UserException(
                    "Cannot delete this value because it is used by a product variant"
            );
        }

        productOptionValueRepository.delete(value);
    }

    /**
     * Get all values belonging to an option.
     *
     * Reading is allowed even when the parent product is inactive.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductOptionValueDTO> findByOption(Long optionId) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());

        List<ProductOptionValue> values =
                productOptionValueRepository.findByOption_IdOrderByIdAsc(
                        optionId
                );

        return values.stream()
                .map(productOptionValueMapper::toDTO)
                .toList();
    }

    // --------------------------------------------------
    // Private helper methods
    // --------------------------------------------------

    private ProductOption findOptionOrThrow(Long optionId) {

        return productOptionRepository.findById(optionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product option not found with ID: " + optionId
                        )
                );
    }

    private ProductOptionValue findValueOrThrow(Long valueId) {

        return productOptionValueRepository.findById(valueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product option value not found with ID: " + valueId
                        )
                );
    }

    /**
     * Ensure the value actually belongs to the option in the URL.
     */
    private ProductOptionValue findValueUnderOptionOrThrow(
            ProductOption option,
            Long valueId
    ) {

        ProductOptionValue value = findValueOrThrow(valueId);

        if (!value.getOption().getId().equals(option.getId())) {
            throw new ResourceNotFoundException(
                    "Product option value not found under option ID: "
                            + option.getId()
            );
        }

        return value;
    }

    private void validateDuplicateValue(
            Long optionId,
            String normalizedValue
    ) {

        boolean duplicate =
                productOptionValueRepository.existsByOption_IdAndValueIgnoreCase(
                        optionId,
                        normalizedValue
                );

        if (duplicate) {
            throw new UserException(
                    "This value already exists for the selected option"
            );
        }
    }

    private String normalizeValue(String value) {

        if (!StringUtils.hasText(value)) {
            throw new UserException("Option value cannot be empty");
        }

        return value.trim();
    }
}