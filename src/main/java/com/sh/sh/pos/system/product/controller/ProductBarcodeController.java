package com.sh.sh.pos.system.product.controller;


import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductBarcodeCreateRequest;
import com.sh.sh.pos.system.product.dto.request.ProductBarcodeUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sh.sh.pos.system.product.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.product.dto.response.ProductBarcodeDTO;
import com.sh.sh.pos.system.product.service.ProductBarcodeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/product-barcodes")
@RequiredArgsConstructor
public class ProductBarcodeController {

    private final ProductBarcodeService barcodeService;

    @PostMapping
    public ResponseEntity<ProductBarcodeDTO> create(
            @Valid @RequestBody ProductBarcodeCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(barcodeService.create(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductBarcodeDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductBarcodeUpdateRequest request
    ) {
        return ResponseEntity.ok(
                barcodeService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        barcodeService.delete(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductBarcodeDTO>> getByProduct(
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                barcodeService.getByProduct(productId)
        );
    }

    @GetMapping("/variant/{variantId}")
    public ResponseEntity<List<ProductBarcodeDTO>> getByVariant(
            @PathVariable Long variantId
    ) {
        return ResponseEntity.ok(
                barcodeService.getByVariant(variantId)
        );
    }

    /**
     * POS register: scan barcode and resolve sellable item.
     */
    @GetMapping("/lookup/{barcode}")
    public ResponseEntity<BarcodeLookupDTO> lookup(
            @PathVariable String barcode
    ) {
        return ResponseEntity.ok(
                barcodeService.lookup(barcode)
        );
    }
}
