package com.sh.sh.pos.system.product.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductBarcodeUpdateRequest {
    @Size(max = 64, message = "Barcode cannot exceed 64 characters")
    private String barcode;

    private String source;

    @Size(max = 120)
    private String note;

    private Boolean primary;

    private Boolean active;
}
