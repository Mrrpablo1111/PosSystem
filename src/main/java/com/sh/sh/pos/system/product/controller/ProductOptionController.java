package com.sh.sh.pos.system.product.controller;

import java.util.List;

import com.sh.sh.pos.system.common.response.ApiResponse;
import com.sh.sh.pos.system.product.dto.request.ProductOptionCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductOptionUpdateRequest;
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

import com.sh.sh.pos.system.product.dto.response.ProductOptionDTO;
import com.sh.sh.pos.system.product.service.ProductOptionService;

import lombok.RequiredArgsConstructor;

    @RestController
    @RequestMapping("/api/product-options")
    @RequiredArgsConstructor
    public class ProductOptionController {

        private final ProductOptionService optionService;

        @PostMapping
        public ResponseEntity<ApiResponse<ProductOptionDTO>> create(
                @Valid @RequestBody ProductOptionCreateRequest request) {

            ProductOptionDTO result = optionService.create(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                            "Product option created successfully",
                            result
                    ));
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<ProductOptionDTO>> update(
                @PathVariable Long id,
                @Valid @RequestBody ProductOptionUpdateRequest request) {

            ProductOptionDTO result = optionService.update(id, request);

            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Product option updated successfully",
                            result
                    )
            );
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> delete(
                @PathVariable Long id) {

            optionService.delete(id);

            return ResponseEntity.ok(
                    ApiResponse.success("Product option deleted successfully")
            );
        }

        @GetMapping("/product/{productId}")
        public ResponseEntity<ApiResponse<List<ProductOptionDTO>>> getByProduct(
                @PathVariable Long productId) {

            List<ProductOptionDTO> result =
                    optionService.findByProduct(productId);

            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Product options retrieved successfully",
                            result
                    )
            );
        }

    }
