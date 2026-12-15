package com.sh.sh.pos.system.barcode.controller;


import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;
import com.sh.sh.pos.system.barcode.service.BarcodeLookupService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/barcodes")
@RequiredArgsConstructor
@Validated
public class BarcodeLookupController {

    private final BarcodeLookupService barcodeLookupService;

    /**
     * POS register: scan barcode and resolve sellable item.
     */
    @GetMapping("/lookup")
    public ResponseEntity<BarcodeLookupDTO> lookup(
            @RequestParam
            @NotBlank
            @Size(max = 64)
            String barcode,

            @RequestParam(required = false)
            @Positive
            Long warehouseId
    ) {
        return ResponseEntity.ok(
                barcodeLookupService.lookup(barcode, warehouseId)
        );
    }
}