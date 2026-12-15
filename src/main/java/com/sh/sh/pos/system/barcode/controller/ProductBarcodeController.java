package com.sh.sh.pos.system.barcode.controller;


import java.util.List;

import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.barcode.dto.request.ProductBarcodeUpdateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.barcode.dto.response.ProductBarcodeDTO;
import com.sh.sh.pos.system.barcode.service.ProductBarcodeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/product-barcodes")
@RequiredArgsConstructor
@Validated
public class ProductBarcodeController {

    private final ProductBarcodeService barcodeService;

    // CREATE
    @PostMapping
    public ResponseEntity<ProductBarcodeDTO> create(
            @Valid @RequestBody ProductBarcodeCreateRequest request
    ) {
        ProductBarcodeDTO response = barcodeService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<ProductBarcodeDTO> update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ProductBarcodeUpdateRequest request
    ) {
        ProductBarcodeDTO response = barcodeService.update(id, request);

        return ResponseEntity.ok(response);
    }

    // SOFT DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @Positive Long id
    ) {
        barcodeService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // GET BY PRODUCT
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductBarcodeDTO>> getByProduct(
            @PathVariable @Positive Long productId
    ) {
        return ResponseEntity.ok(
                barcodeService.getByProduct(productId)
        );
    }

    // GET BY VARIANT
    @GetMapping("/variant/{variantId}")
    public ResponseEntity<List<ProductBarcodeDTO>> getByVariant(
            @PathVariable @Positive Long variantId
    ) {
        return ResponseEntity.ok(
                barcodeService.getByVariant(variantId)
        );
    }
}
