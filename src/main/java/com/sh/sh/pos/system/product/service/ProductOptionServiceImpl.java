package com.sh.sh.pos.system.product.service;

import java.util.List;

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

@Service
@RequiredArgsConstructor
public class ProductOptionServiceImpl implements ProductOptionService {

    private final ProductOptionRepository optionRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductOptionDTO create(ProductOptionDTO productOptionDTO) {
        Product product = productRepository.findById(productOptionDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productOptionDTO.getProductId()));

        ProductOption option = ProductOptionMapper.toEntity(productOptionDTO, product);

        return ProductOptionMapper.toDTO(optionRepository.save(option));
    }

    @Override
    @Transactional
    public ProductOptionDTO update(Long id, ProductOptionDTO productOptionDTO) {
        ProductOption option = findOptionOrThrow(id);

        option.setName(productOptionDTO.getName());

        return ProductOptionMapper.toDTO(optionRepository.save(option));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        optionRepository.delete(findOptionOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductOptionDTO> findByProduct(Long productId) {
        return optionRepository.findByProductId(productId)
                .stream()
                .map(ProductOptionMapper::toDTO)
                .toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private ProductOption findOptionOrThrow(Long id) {
        return optionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Option not found with id: " + id));
    }
}