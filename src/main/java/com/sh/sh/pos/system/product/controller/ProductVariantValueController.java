package com.sh.sh.pos.system.product.controller;

import com.sh.sh.pos.system.common.response.ApiResponse;
import com.sh.sh.pos.system.product.dto.request.ProductVariantValueRequestDTO;
import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;
import com.sh.sh.pos.system.product.service.ProductVariantValueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-variants/{variantId}/values")
@RequiredArgsConstructor
public class ProductVariantValueController {

    private final ProductVariantValueService variantValueService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> addValues(
            @PathVariable Long variantId,
            @Valid @RequestBody ProductVariantValueRequestDTO request) {

        variantValueService.addValues(
                variantId,
                request.getOptionValueIds()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Variant option values added successfully"
                ));
    }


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
