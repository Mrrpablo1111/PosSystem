package com.sh.sh.pos.system.product.controller;

import java.util.List;

import com.sh.sh.pos.system.common.response.ApiResponse;
import com.sh.sh.pos.system.product.dto.request.ProductOptionValueCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionValueUpdateRequest;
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

import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;
import com.sh.sh.pos.system.product.service.ProductOptionValueService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/product-options/{optionId}/values")
@RequiredArgsConstructor
public class ProductOptionValueController {

    private final ProductOptionValueService valueService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductOptionValueDTO>> create(
            @PathVariable Long optionId,
            @Valid @RequestBody ProductOptionValueCreateRequest request) {

        ProductOptionValueDTO result =
                valueService.create(optionId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Product option value created successfully",
                        result
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductOptionValueDTO>> update(
            @PathVariable Long optionId,
            @PathVariable Long id,
            @Valid @RequestBody ProductOptionValueUpdateRequest request) {

        ProductOptionValueDTO result =
                valueService.update(optionId, id, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product option value updated successfully",
                        result
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long optionId,
            @PathVariable Long id) {

        valueService.delete(optionId, id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product option value deleted successfully"
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductOptionValueDTO>>> getByOption(
            @PathVariable Long optionId) {

        List<ProductOptionValueDTO> result =
                valueService.findByOption(optionId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Product option values retrieved successfully",
                        result
                )
        );
    }
}
