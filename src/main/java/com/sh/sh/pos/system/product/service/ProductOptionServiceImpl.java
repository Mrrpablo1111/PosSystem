package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.dto.request.ProductOptionCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionUpdateRequest;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantValueRepository;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.product.mapper.ProductOptionMapper;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductOption;
import com.sh.sh.pos.system.product.dto.response.ProductOptionDTO;
import com.sh.sh.pos.system.product.repository.ProductOptionRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductOptionServiceImpl implements ProductOptionService {

    private final ProductOptionRepository productOptionRepository;
    private final ProductRepository productRepository;
    private final ProductVariantValueRepository productVariantValueRepository;
    private final ProductStatusValidator productStatusValidator;
    private final ProductOptionMapper productOptionMapper;
    private final SecurityUtil securityUtil;

    /**
     * Create a new option for a product.
     */
    @Override
    public ProductOptionDTO create(ProductOptionCreateRequest request) {

        Product product = findProductOrThrow(request.productId());

        // Verify that the current user can access this product's store.
        securityUtil.checkAuthority(product);

        productStatusValidator.requireActive(product);

        String normalizedName = normalizeName(request.name());

        // Option names must be unique within the same product.
        if (productOptionRepository.existsByProduct_IdAndNameIgnoreCase(
                product.getId(),
                normalizedName
        )) {
            throw new UserException(
                    "An option with this name already exists for this product"
            );
        }

        ProductOption option = productOptionMapper.toEntity(
                new ProductOptionCreateRequest(product.getId(), normalizedName),
                product
        );

        ProductOption savedOption = productOptionRepository.save(option);

        return productOptionMapper.toDTO(savedOption);
    }

    /**
     * Update an existing option.
     *
     * The option cannot be moved to another product.
     */
    @Override
    public ProductOptionDTO update(
            Long optionId,
            ProductOptionUpdateRequest request
    ) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());
        productStatusValidator.requireActive(option.getProduct());
        String normalizedName = normalizeName(request.name());

        boolean duplicate = productOptionRepository
                .existsByProduct_IdAndNameIgnoreCaseAndIdNot(
                        option.getProduct().getId(),
                        normalizedName,
                        option.getId()
                );

        if (duplicate) {
            throw new UserException(
                    "An option with this name already exists for this product"
            );
        }

        productOptionMapper.updateEntity(
                new ProductOptionUpdateRequest(normalizedName),
                option
        );

        return productOptionMapper.toDTO(option);
    }

    /**
     * Delete an option and its values.
     *
     * Deletion is rejected if any of its values are used by product variants.
     */
    @Override
    public void delete(Long optionId) {

        ProductOption option = findOptionOrThrow(optionId);

        securityUtil.checkAuthority(option.getProduct());
        productStatusValidator.requireActive(option.getProduct());
        for (ProductOptionValue value : option.getValues()) {

            boolean isUsedByVariant =
                    productVariantValueRepository.existsByOptionValue_Id(
                            value.getId()
                    );

            if (isUsedByVariant) {
                throw new UserException(
                        "Cannot delete this option because one or more values "
                                + "are used by product variants"
                );
            }
        }

        // ProductOption has cascade = ALL and orphanRemoval = true.
        // Its values will be deleted together with the option.
        productOptionRepository.delete(option);
    }

    /**
     * Get all options belonging to a product.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductOptionDTO> findByProduct(Long productId) {

        Product product = findProductOrThrow(productId);

        securityUtil.checkAuthority(product);

        List<ProductOption> options =
                productOptionRepository.findAllWithValuesByProductId(productId);

        return productOptionMapper.toDTOList(options);
    }

    // --------------------------------------------------
    // Private helper methods
    // --------------------------------------------------

    private Product findProductOrThrow(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + productId
                        )
                );
    }

    private ProductOption findOptionOrThrow(Long optionId) {

        return productOptionRepository.findById(optionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product option not found with ID: " + optionId
                        )
                );
    }

    private String normalizeName(String name) {

        if (!StringUtils.hasText(name)) {
            throw new UserException("Option name cannot be empty");
        }

        return name.trim();
    }
}