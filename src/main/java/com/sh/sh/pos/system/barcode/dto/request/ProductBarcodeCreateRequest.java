package com.sh.sh.pos.system.barcode.dto.request;

import com.sh.sh.pos.system.domain.BarcodeFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductBarcodeCreateRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    private Long variantId;

    @NotBlank(message = "Barcode is required")
    @Size(max = 64, message = "Barcode cannot exceed 64 characters")
    private String barcode;

    private BarcodeFormat format;
    private String source;

    @Size(max = 120)
    private String note;

    private Boolean primary = false;

    private Boolean active = true;
}
