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

    /**
     * Create a value under an existing product option.
     */
    @Override
    public ProductOptionValueDTO create(
            ProductOptionValueCreateRequest request
    ) {

        ProductOption option = findOptionOrThrow(request.optionId());

        securityUtil.checkAuthority(option.getProduct());

        String normalizedValue = normalizeValue(request.value());

        boolean duplicate =
                productOptionValueRepository.existsByOption_IdAndValueIgnoreCase(
                        option.getId(),
                        normalizedValue
                );

        if (duplicate) {
            throw new UserException(
                    "This value already exists for the selected option"
            );
        }

        ProductOptionValue value = productOptionValueMapper.toEntity(
                new ProductOptionValueCreateRequest(
                        option.getId(),
                        normalizedValue
                ),
                option
        );

        ProductOptionValue savedValue =
                productOptionValueRepository.save(value);

        return productOptionValueMapper.toDTO(savedValue);
    }

    /**
     * Update an existing option value.
     *
     * The value stays under its original option.
     */
    @Override
    public ProductOptionValueDTO update(
            Long valueId,
            ProductOptionValueUpdateRequest request
    ) {

        ProductOptionValue value = findValueOrThrow(valueId);

        ProductOption option = value.getOption();

        securityUtil.checkAuthority(option.getProduct());

        String normalizedValue = normalizeValue(request.value());

        boolean duplicate =
                productOptionValueRepository
                        .existsByOption_IdAndValueIgnoreCaseAndIdNot(
                                option.getId(),
                                normalizedValue,
                                value.getId()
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
     * Delete an option value.
     *
     * A value cannot be deleted while a product variant references it.
     */
    @Override
    public void delete(Long valueId) {

        ProductOptionValue value = findValueOrThrow(valueId);

        securityUtil.checkAuthority(value.getOption().getProduct());

        boolean isUsedByVariant =
                productVariantValueRepository.existsByOptionValue_Id(
                        value.getId()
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

    private String normalizeValue(String value) {

        if (!StringUtils.hasText(value)) {
            throw new UserException("Option value cannot be empty");
        }

        return value.trim();
    }
}