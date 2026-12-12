package com.sh.sh.pos.system.product.controller;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.GenerateVariantsRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantGenerationResultDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductVariantsRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import com.sh.sh.pos.system.common.response.ApiResponse;
import com.sh.sh.pos.system.product.service.ProductVariantService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductVariantController {

    private final ProductVariantService variantService;

    // Create variant under a product
    @PostMapping("/products/{productId}/variants")
    public ResponseEntity<ProductVariantDTO> create(
            @PathVariable Long productId,
            @Valid @RequestBody ProductVariantsRequestDTO request) {

        ProductVariantDTO response =
                variantService.create(productId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update variant
    @PutMapping("/product-variants/{id}")
    public ResponseEntity<ProductVariantDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductVariantUpdateRequestDTO request) {

        return ResponseEntity.ok(
                variantService.update(id, request)
        );
    }

    @PostMapping("/products/{productId}/variants/generate")
    public ResponseEntity<ProductVariantGenerationResultDTO> generateVariants(
            @PathVariable Long productId,
            @Valid @RequestBody GenerateVariantsRequestDTO request) {

        ProductVariantGenerationResultDTO response =
                variantService.generateVariants(productId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get one variant
    @GetMapping("/product-variants/{id}")
    public ResponseEntity<ProductVariantDTO> get(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                variantService.get(id)
        );
    }

    // Get all variants belonging to a product
    @GetMapping("/products/{productId}/variants")
    public ResponseEntity<List<ProductVariantDTO>> getByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                variantService.getByProduct(productId)
        );
    }

    // Deactivate variant
    @DeleteMapping("/product-variants/{id}")
    public ResponseEntity<ApiResponse> delete(
            @PathVariable Long id) {

        variantService.delete(id);

        return ResponseEntity.ok(
                ApiResponse.success("Product deleted successfully")
        );
    }


}
