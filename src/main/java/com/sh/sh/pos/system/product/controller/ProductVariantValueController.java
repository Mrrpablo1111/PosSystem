package com.sh.sh.pos.system.product.controller;

import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;
import com.sh.sh.pos.system.product.service.ProductVariantValueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product-variants/{variantId}/values")
@RequiredArgsConstructor
public class ProductVariantValueController {

    private final ProductVariantValueService variantValueService;

    /**
     * Get selected option values for a product variant.
     */
    @GetMapping
    public ResponseEntity<List<ProductVariantValueDTO>> findByVariant(
            @PathVariable Long variantId
    ) {
        return ResponseEntity.ok(
                variantValueService.findByVariant(variantId)
        );
    }
}
